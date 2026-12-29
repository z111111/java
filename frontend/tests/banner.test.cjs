const assert = require('node:assert/strict');
const { test } = require('node:test');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');

function page(getBanners) {
  const file = fs.readFileSync(path.join(__dirname, '../src/views/Home.vue'), 'utf8');
  const source = file.split('<script>')[1].split('</script>')[0]
    .replace(/^import .*;\r?$/gm, '').replace('export default', 'module.exports =');
  const context = { module: { exports: {} }, AppTabbar: {}, getBanners };
  vm.runInNewContext(source, context);
  const component = context.module.exports;
  return { ...component.data(), ...component.methods };
}

test('loads API records and handles an empty list', async () => {
  for (const items of [[], [{ id: 1, title: '夏长', imageUrl: '/summer.png' }]]) {
    const home = page(async () => items);
    await home.loadBanners();
    assert.equal(home.banners, items);
    assert.equal(home.loading, false);
    assert.equal(home.failed, false);
  }
});

test('failure is retryable and duplicate requests are blocked', async () => {
  let calls = 0;
  let resolve;
  const home = page(() => {
    calls++;
    if (calls === 1) return Promise.reject(new Error('offline'));
    return new Promise(done => { resolve = done; });
  });
  await home.loadBanners();
  assert.equal(home.failed, true);
  const retry = home.loadBanners();
  await home.loadBanners();
  assert.equal(calls, 2);
  resolve([]);
  await retry;
  assert.equal(home.failed, false);
  assert.equal(home.loading, false);
});
