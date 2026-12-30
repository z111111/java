<template>
  <div class="channel-detail fxh-page">
    <app-nav-bar title="渠道活动详情" @back="$router.replace({ name: 'chActList' })" />
    <div v-if="loading" class="channel-detail__state"><van-loading>加载中</van-loading></div>
    <div v-else-if="failed" class="channel-detail__state">
      <van-empty description="活动不存在、无权查看或加载失败" />
      <van-button size="small" @click="load">重新加载</van-button>
    </div>
    <template v-else-if="activity">
      <section class="channel-detail__card">
        <div class="channel-detail__tags"><van-tag color="#b48c4a" plain>{{ typeLabel(activity.type) }}</van-tag><van-tag :color="activity.status === 'ongoing' ? '#c8102e' : '#b3a58e'">{{ statusLabel(activity.status) }}</van-tag></div>
        <h1>{{ activity.title }}</h1>
        <p>活动时间：{{ activity.startDate }} ～ {{ activity.endDate }}</p>
        <p>活动范围：{{ activity.scopeText }}</p>
        <p class="channel-detail__award">命中奖励 {{ activity.awardCount }} 条</p>
      </section>
      <section class="channel-detail__card">
        <h2>活动规则</h2>
        <p class="channel-detail__rules">{{ activity.rules || '暂无活动规则' }}</p>
      </section>
    </template>
  </div>
</template>

<script>
import AppNavBar from '@/components/AppNavBar.vue';
import { getChannelActivity } from '@/api/channelActivity';
import { channelTypeLabel, channelStatusLabel } from '@/utils/channelActivity';

export default {
  name: 'ChannelActivityDetail',
  components: { AppNavBar },
  data() { return { activity: null, loading: false, failed: false, generation: 0 }; },
  created() { this.load(); },
  watch: { '$route.params.id'() { this.load(); } },
  beforeDestroy() { this.generation++; },
  methods: {
    typeLabel: channelTypeLabel,
    statusLabel: channelStatusLabel,
    async load() {
      const generation = ++this.generation;
      this.loading = true;
      this.failed = false;
      this.activity = null;
      try {
        const result = await getChannelActivity(this.$route.params.id);
        if (generation === this.generation) this.activity = result;
      } catch (error) {
        if (generation === this.generation) this.failed = true;
      } finally {
        if (generation === this.generation) this.loading = false;
      }
    }
  }
};
</script>

<style scoped>
.channel-detail ::v-deep .van-nav-bar { background: #c8102e; }
.channel-detail ::v-deep .van-nav-bar__title, .channel-detail ::v-deep .van-nav-bar .van-icon { color: white; }
.channel-detail__card { margin: 14px 14px 0; padding: 18px; border: 1px solid #efdfc6; border-radius: 14px; background: #fffaf1; }
.channel-detail__tags { display: flex; justify-content: space-between; }
.channel-detail h1 { font-size: 19px; line-height: 1.6; }
.channel-detail h2 { font-size: 15px; border-left: 3px solid #c8102e; padding-left: 8px; }
.channel-detail p { color: #88775c; font-size: 13px; line-height: 1.8; overflow-wrap: anywhere; }
.channel-detail__award { border-top: 1px dashed #ecdabc; padding-top: 12px; }
.channel-detail__rules { white-space: pre-wrap; }
.channel-detail__state { text-align: center; padding: 60px 16px; }
</style>
