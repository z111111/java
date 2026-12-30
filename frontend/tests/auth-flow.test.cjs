const assert = require('node:assert/strict');
const { test } = require('node:test');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

function load(file, scope = {}) {
  let source = fs.readFileSync(path.join(__dirname, '../src', file), 'utf8');
  if (file.endsWith('.vue')) source = source.split('<script>')[1].split('</script>')[0];
  source = source.replace(/^import .*;\r?$/gm, '').replace('export default', 'module.exports =');
  const context = { module: { exports: {} }, ...scope };
  const result = vm.runInNewContext(source, context);
  return { exported: context.module.exports, result };
}

function loginPage(overrides = {}) {
  const messages = [];
  const calls = [];
  const { exported: component } = load('views/Login.vue', {
    Toast: message => messages.push(message),
    getErrorMessage: (code, message) => message || String(code),
    login: async params => { calls.push(params); return { token: 'test', user: { role: params.role } }; },
    ...overrides
  });
  const events = [];
  const page = {
    ...component.data(), ...component.methods,
    $store: { dispatch: async name => events.push(name) },
    $router: { replace: async route => events.push(route.name) }
  };
  return { page, messages, calls, events };
}

test('login validates agreement, phone and password without sending requests', async () => {
  const { page, calls, messages } = loginPage();
  await page.onLogin();
  assert.equal(messages.pop(), '40302');
  page.agree = true;
  await page.onLogin();
  assert.equal(messages.pop(), '40002');
  page.phone = '13800000000';
  await page.onLogin();
  assert.equal(messages.pop(), '请输入密码');
  assert.equal(calls.length, 0);
});

test('both roles save login before replacing route, clear password and prevent duplicates', async () => {
  for (const role of ['terminal', 'promoter']) {
    const { page, calls, events } = loginPage();
    Object.assign(page, { role, phone: ' 13800000000 ', password: 'test-password', agree: true });
    const pending = page.onLogin();
    await page.onLogin();
    await pending;
    assert.equal(calls.length, 1);
    assert.equal(calls[0].role, role);
    assert.equal(calls[0].phone, '13800000000');
    assert.equal(calls[0].loginType, 'password');
    assert.equal(calls[0].agreementAccepted, true);
    assert.deepEqual(events, ['LoginSuccess', 'home']);
    assert.equal(page.password, '');
    assert.equal(page.loading, false);
  }
});

test('API failure is shown once and does not navigate', async () => {
  const { page, messages, events } = loginPage({
    login: async () => { throw { code: 40101, message: '密码错误', notified: true }; }
  });
  Object.assign(page, { phone: '13800000000', password: 'wrong', agree: true });
  await page.onLogin();
  assert.equal(messages.length, 0);
  assert.equal(events.length, 0);
  assert.equal(page.loading, false);
});

test('refresh restores user from server; failed validation clears auth before mounting', async () => {
  for (const success of [true, false]) {
    const events = [];
    function Vue() { this.$mount = () => events.push('mount'); }
    Vue.use = () => {};
    Vue.config = {};
    const store = {
      getters: { isLogin: true },
      commit: name => events.push(name)
    };
    const { result } = load('main.js', {
      Vue, Vant: {}, App: {}, router: {}, store,
      getMe: async () => { if (!success) throw new Error('expired'); return { role: 'promoter' }; }
    });
    await result;
    assert.deepEqual(events, [success ? 'SET_USER_INFO' : 'CLEAR_AUTH', 'mount']);
  }
});

test('logout cancellation and request failure preserve session; success clears it', async () => {
  for (const outcome of ['cancel', 'failure', 'success']) {
    const events = [];
    const { exported: component } = load('views/Mine.vue', {
      AppNavBar: {}, AppTabbar: {}, Toast: () => {},
      Dialog: { confirm: async () => { if (outcome === 'cancel') throw new Error('cancel'); } },
      logout: async () => { events.push('request'); if (outcome === 'failure') throw { notified: true }; }
    });
    const page = {
      ...component.data(), ...component.methods,
      $store: { dispatch: async name => events.push(name) },
      $router: { replace: async route => events.push(route.name) }
    };
    await page.onLogout();
    assert.deepEqual(events, outcome === 'cancel' ? [] : outcome === 'failure'
      ? ['request'] : ['request', 'Logout', 'login']);
    assert.equal(page.loggingOut, false);
  }
});

test('request sends jwt and clears state on unauthorized; network error is marked as shown', async () => {
  let beforeRequest, onSuccess, onFailure;
  const events = [];
  const service = {
    interceptors: {
      request: { use: handler => { beforeRequest = handler; } },
      response: { use: (ok, fail) => { onSuccess = ok; onFailure = fail; } }
    }
  };
  load('utils/request.js', {
    axios: { create: () => service }, Toast: message => events.push(message),
    router: { currentRoute: { name: 'mine' }, replace: route => events.push(route.name) },
    store: { commit: name => events.push(name) },
    getToken: () => 'test-jwt', getErrorMessage: code => String(code),
    process: { env: {} }
  });
  assert.equal(beforeRequest({}).headers.jwt, 'test-jwt');
  for (const code of [0, 200]) assert.equal(onSuccess({ data: { code, data: 'ok' } }), 'ok');
  await assert.rejects(onSuccess({ data: { code: 40102, message: 'expired' } }), error => error.notified);
  assert.deepEqual(events, ['CLEAR_AUTH', 'login', '40102']);
  const networkError = new Error('offline');
  await assert.rejects(onFailure(networkError), error => error === networkError && error.notified);
});
