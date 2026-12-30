<template>
  <div class="fxh-page">
    <section class="home-banner" aria-label="首页轮播图">
      <div v-if="loading" class="home-banner__state"><van-loading>加载中</van-loading></div>
      <div v-else-if="failed" class="home-banner__state" role="status">
        <p>轮播图加载失败</p>
        <van-button size="small" @click="loadBanners">重新加载</van-button>
      </div>
      <van-swipe v-else-if="banners.length" :key="revision" :autoplay="banners.length > 1 ? 4000 : 0"
                 :show-indicators="banners.length > 1" :loop="banners.length > 1" indicator-color="#c8102e">
        <van-swipe-item v-for="banner in banners" :key="banner.id">
          <van-image class="home-banner__image" :src="banner.imageUrl" :alt="banner.title" fit="contain">
            <template #error><span>图片加载失败</span></template>
          </van-image>
        </van-swipe-item>
      </van-swipe>
      <div v-else class="home-banner__state">暂无轮播图</div>
    </section>
    <div class="fxh-page-body">
      <van-cell title="渠道扫码活动" icon="scan" is-link :to="{ name: 'chActList' }" />
      <div class="fxh-placeholder">
        <h3 class="fxh-placeholder__title">首页骨架</h3>
        <p>角色权益与数据展示待后续切片实现</p>
      </div>
    </div>
    <app-tabbar />
  </div>
</template>

<script>
import AppTabbar from '@/components/AppTabbar.vue';
import { getBanners } from '@/api/banner';

export default {
  name: 'Home',
  components: { AppTabbar },
  data() {
    return { banners: [], loading: false, failed: false, revision: 0 };
  },
  created() {
    this.loadBanners();
  },
  methods: {
    async loadBanners() {
      if (this.loading) return;
      this.loading = true;
      this.failed = false;
      try {
        this.banners = await getBanners();
        this.revision += 1;
      } catch (error) {
        this.failed = true;
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>

<style scoped>
.home-banner {
  background: #edf3f1;
}
.home-banner__image {
  display: block;
  width: 100%;
  aspect-ratio: 1 / 1;
}
.home-banner__state {
  min-height: 220px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #969799;
}
</style>
