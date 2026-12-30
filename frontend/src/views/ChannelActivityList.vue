<template>
  <div class="channel-page">
    <app-nav-bar title="渠道扫码活动" @back="$router.replace({ name: 'workbench' })" />
    <div class="channel-toolbar">
      <div class="channel-tabs" role="tablist" aria-label="活动分类">
        <button v-for="item in types" :key="item.key" role="tab" :aria-selected="type === item.key"
                :class="{ active: type === item.key }" @click="selectType(item.key)">
          {{ item.label }} <small>{{ counts[item.key] }}</small>
        </button>
      </div>
      <p class="channel-permission"><van-icon name="checked" color="#62a87d" /> 按数据权限展示：仅列出「活动范围覆盖本门店」且「奖励规则含终端奖励」的活动</p>
    </div>
    <div ref="scroll" class="channel-scroll">
      <van-pull-refresh v-model="refreshing" @refresh="refresh">
        <van-list v-model="loading" :finished="finished" :error="failed" error-text="加载失败，点击重试"
                  finished-text="已显示全部活动" @load="loadMore" @update:error="failed = $event">
          <button v-for="activity in records" :key="activity.id" class="channel-card" @click="openDetail(activity.id)">
            <span class="channel-status" :class="activity.status">{{ statusLabel(activity.status) }}</span>
            <span class="channel-type" :class="activity.type">{{ typeLabel(activity.type) }}</span>
            <h2>{{ activity.title }}</h2>
            <p><span>活动时间</span> {{ activity.startDate }} ～ {{ activity.endDate }}</p>
            <p><span>活动范围</span> {{ activity.scopeText }}</p>
            <div class="channel-card__footer">
              <span class="channel-award">♙ 命中奖励 {{ activity.awardCount }} 条</span>
              <span class="channel-more">查看详情 ›</span>
            </div>
          </button>
          <van-empty v-if="!loading && !failed && records.length === 0" description="暂无可见活动" />
        </van-list>
      </van-pull-refresh>
    </div>
  </div>
</template>

<script>
import AppNavBar from '@/components/AppNavBar.vue';
import { getChannelActivities } from '@/api/channelActivity';
import { CHANNEL_TYPES, channelTypeLabel, channelStatusLabel } from '@/utils/channelActivity';

export default {
  name: 'ChannelActivityList',
  components: { AppNavBar },
  data() {
    return { types: CHANNEL_TYPES, type: 'all', counts: { all: 0, profit: 0, bc: 0, reverse: 0 },
      records: [], page: 1, loading: false, refreshing: false, finished: false, failed: false, generation: 0 };
  },
  beforeDestroy() { this.generation++; },
  methods: {
    typeLabel: channelTypeLabel,
    statusLabel: channelStatusLabel,
    selectType(type) {
      if (this.type === type) return;
      this.type = type;
      this.refresh();
    },
    refresh() {
      this.generation++;
      this.records = [];
      this.page = 1;
      this.finished = false;
      this.failed = false;
      if (this.$refs.scroll) this.$refs.scroll.scrollTop = 0;
      this.loading = true;
      return this.loadMore();
    },
    async loadMore() {
      const generation = this.generation;
      const page = this.page;
      this.loading = true;
      this.failed = false;
      try {
        const result = await getChannelActivities({ type: this.type, page, pageSize: 10 });
        if (generation !== this.generation) return;
        this.records = page === 1 ? result.records : this.records.concat(result.records);
        this.counts = result.counts;
        this.page = page + 1;
        this.finished = this.records.length >= result.total || result.records.length === 0;
      } catch (error) {
        if (generation === this.generation) this.failed = true;
      } finally {
        if (generation === this.generation) {
          this.loading = false;
          this.refreshing = false;
        }
      }
    },
    openDetail(id) {
      this.$router.push({ name: 'chActDetail', params: { id } });
    }
  }
};
</script>

<style scoped>
.channel-page { height: 100vh; height: 100dvh; display: flex; flex-direction: column; background: #f6f5f3; }
.channel-page ::v-deep .van-nav-bar { background: #c8102e; flex-shrink: 0; }
.channel-page ::v-deep .van-nav-bar__title, .channel-page ::v-deep .van-nav-bar .van-icon { color: #fff; }
.channel-toolbar { padding: 12px 14px 10px; background: #fff; flex-shrink: 0; }
.channel-tabs { display: flex; gap: 6px; }
.channel-tabs button { flex: 1; white-space: nowrap; border: 1px solid #efdfc4; border-radius: 20px; padding: 7px 5px; color: #927953; background: #fffdfa; font-size: 11px; }
.channel-tabs button.active { background: #c8102e; color: white; border-color: #c8102e; box-shadow: 0 3px 8px #c8102e22; }
.channel-tabs small { font-size: 10px; }
.channel-permission { display: flex; gap: 6px; margin: 10px 0 0; padding: 10px; border: 1px solid #f1dbb0; border-radius: 9px; background: #fff4df; font-size: 10px; line-height: 1.6; color: #8b662f; }
.channel-scroll { flex: 1; min-height: 0; overflow-y: auto; overscroll-behavior: contain; }
.channel-scroll ::v-deep .van-pull-refresh { min-height: 100%; }
.channel-scroll ::v-deep .van-list { padding: 14px; }
.channel-card { position: relative; display: block; width: 100%; padding: 15px 13px 12px; margin: 0 0 12px; text-align: left; font: inherit; color: #25202b; border: 1px solid #efdfc6; border-radius: 14px; background: linear-gradient(130deg, #fffefa, #fff9ee); box-shadow: 0 4px 12px #68542609; overflow: hidden; }
.channel-type { display: inline-block; padding: 2px 6px; border: 1px solid #efd6a4; border-radius: 4px; font-size: 10px; color: #a67b2c; background: #fff1d7; }
.channel-type.bc { background: #ffeded; color: #bf1633; border-color: #ffc3cd; }
.channel-type.reverse { background: #eef5ed; color: #557a50; border-color: #d0e2cd; }
.channel-status { position: absolute; right: 0; top: 0; padding: 4px 10px; border-bottom-left-radius: 9px; font-size: 10px; color: white; background: #b5aa98; }
.channel-status.ongoing { background: #c8102e; }
.channel-status.upcoming { background: #d1a14e; }
.channel-card h2 { font-size: 14px; line-height: 1.5; margin: 9px 0; padding-right: 8px; }
.channel-card p { margin: 7px 0; color: #706452; font-size: 11px; line-height: 1.6; }
.channel-card p > span { color: #a18e72; margin-right: 5px; }
.channel-card__footer { display: flex; justify-content: space-between; align-items: center; border-top: 1px dashed #ecdabc; padding-top: 10px; margin-top: 10px; font-size: 10px; }
.channel-award { color: #a07830; background: #fff1d7; border-radius: 4px; padding: 2px 6px; }
.channel-more { color: #c8102e; font-weight: 600; }
</style>
