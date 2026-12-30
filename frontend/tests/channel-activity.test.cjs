const assert = require('node:assert/strict');
const { test } = require('node:test');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');

function page(name, api) {
  const source = fs.readFileSync(path.join(__dirname, '../src/views/' + name + '.vue'), 'utf8')
    .split('<script>')[1].split('</script>')[0]
    .replace(/^import .*;/gm, '').replace('export default', 'module.exports =');
  const context = { module: { exports: {} }, AppNavBar: {}, CHANNEL_TYPES: [],
    channelTypeLabel: value => value, channelStatusLabel: value => value, ...api };
  vm.runInNewContext(source, context);
  const component = context.module.exports;
  return { ...component.data(), ...component.methods, $refs: {}, $route: { params: { id: '1' } } };
}
const result = (id, total = 1) => ({ records: [{ id }], total, counts: { all: total, profit: total, bc: 0, reverse: 0 } });

test('pagination retains counts and retries the same page after failure', async () => {
  const calls = [];
  const list = page('ChannelActivityList', { getChannelActivities: async args => {
    calls.push(args.page);
    if (calls.length === 2) throw new Error('offline');
    return result(String(args.page), 2);
  } });
  await list.loadMore();
  await list.loadMore();
  assert.equal(list.page, 2);
  assert.equal(list.failed, true);
  await list.loadMore();
  assert.deepEqual(calls, [1, 2, 2]);
  assert.equal(list.records.length, 2);
  assert.equal(list.counts.all, 2);
  assert.equal(list.finished, true);
});

test('category switch ignores an older response', async () => {
  const pending = [];
  const list = page('ChannelActivityList', { getChannelActivities: args => new Promise(resolve => pending.push({ args, resolve })) });
  const old = list.loadMore();
  list.selectType('bc');
  pending[1].resolve(result('new'));
  await new Promise(resolve => setImmediate(resolve));
  pending[0].resolve(result('old'));
  await old;
  assert.equal(list.records[0].id, 'new');
  assert.equal(list.type, 'bc');
});

test('empty results finish loading', async () => {
  const list = page('ChannelActivityList', { getChannelActivities: async () => ({ ...result(''), records: [], total: 0 }) });
  await list.loadMore();
  assert.equal(list.finished, true);
  assert.equal(list.records.length, 0);
});

test('detail ignores stale responses and clears previous data on failure', async () => {
  const pending = [];
  const detail = page('ChannelActivityDetail', { getChannelActivity: () => new Promise((resolve, reject) => pending.push({ resolve, reject })) });
  const old = detail.load();
  const current = detail.load();
  pending[1].resolve({ id: 'new' });
  await current;
  pending[0].resolve({ id: 'old' });
  await old;
  assert.equal(detail.activity.id, 'new');
  const failed = detail.load();
  pending[2].reject(new Error('offline'));
  await failed;
  assert.equal(detail.activity, null);
  assert.equal(detail.failed, true);
  assert.equal(detail.loading, false);
});
