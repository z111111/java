const assert = require('node:assert/strict');
const { test } = require('node:test');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');

function setup(overrides = {}) {
  let source = fs.readFileSync(path.join(__dirname, '../src/views/ForgotPassword.vue'), 'utf8');
  source = source.split('<script>')[1].split('</script>')[0]
    .replace(/^import .*;\r?$/gm, '').replace('export default', 'module.exports =');
  const messages = [], calls = [], events = [], timers = [];
  const Toast = text => messages.push(text);
  Toast.success = Toast;
  const scope = {
    module: { exports: {} }, Toast, AppNavBar: {}, Date,
    getErrorMessage: (code, message) => message || String(code),
    sendSmsCode: async (...args) => { calls.push(args); return { cooldown: 60, devCode: '123456' }; },
    resetPassword: async body => { calls.push(body); },
    setInterval: callback => { timers.push(callback); return timers.length; },
    clearInterval: () => {}, ...overrides
  };
  vm.runInNewContext(source, scope);
  const component = scope.module.exports;
  const route = { query: { phone: '13800000000', role: 'promoter' } };
  const page = {
    ...component.data.call({ $route: route }), ...component.methods,
    $store: { commit: name => events.push(name) },
    $router: { replace: async route => events.push(route.name) }
  };
  Object.defineProperty(page, 'busy', { get: () => component.computed.busy.call(page) });
  return { page, component, messages, calls, events, timers };
}

test('validates phone, code, password strength and confirmation before reset', async () => {
  const { page, calls } = setup();
  for (const values of [
    { phone: '123' },
    { phone: '13800000000', smsCode: 'bad' },
    { smsCode: '123456', newPassword: 'weak' },
    { newPassword: 'Strong@123', confirmPassword: 'different' }
  ]) {
    Object.assign(page, values);
    await page.submit();
  }
  assert.equal(calls.length, 0);
});

test('sends role and scene, shows local code, blocks cooldown and clears timer on destruction', async () => {
  const { page, component, calls, timers } = setup();
  await page.sendCode();
  assert.equal(calls[0].join(','), '13800000000,reset_pwd,promoter');
  assert.equal(page.devCode, '123456');
  assert.equal(page.remaining, 60);
  await page.sendCode();
  assert.equal(calls.length, 1);
  assert.equal(timers.length, 1);
  component.watch.phone.call(page);
  assert.equal(page.devCode, '');
  assert.equal(page.smsCode, '');
  component.beforeDestroy.call(page);
});

test('successful reset clears secrets and authentication before returning to login', async () => {
  let finish;
  const { page, calls, events } = setup({ resetPassword: body => {
    calls.push(body);
    return new Promise(resolve => { finish = resolve; });
  } });
  Object.assign(page, { smsCode: '123456', newPassword: 'Strong@123', confirmPassword: 'Strong@123' });
  const first = page.submit();
  await page.submit();
  assert.equal(calls.length, 1);
  assert.equal(calls[0].role, 'promoter');
  finish();
  await first;
  assert.deepEqual(events, ['CLEAR_AUTH', 'login']);
  for (const field of ['smsCode', 'newPassword', 'confirmPassword', 'devCode']) assert.equal(page[field], '');
  assert.equal(page.saving, false);
});

test('failed reset preserves input and does not navigate or duplicate notification', async () => {
  const { page, messages, events } = setup({ resetPassword: async () => { throw { notified: true }; } });
  Object.assign(page, { smsCode: '123456', newPassword: 'Strong@123', confirmPassword: 'Strong@123' });
  await page.submit();
  assert.deepEqual(events, []);
  assert.deepEqual(messages, []);
  assert.equal(page.saving, false);
  assert.equal(page.newPassword, 'Strong@123');
});
