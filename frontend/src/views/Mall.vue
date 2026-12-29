<template>
  <div class="fxh-page">
    <app-nav-bar title="商城" :show-back="false" />
    <div class="fxh-page-body">
      <div class="fxh-placeholder">
        <h3 class="fxh-placeholder__title">商城骨架</h3>
        <p>积分商城页面待后续切片实现</p>
      </div>
    </div>
    <app-tabbar />
  </div>
</template>

<script>
import AppNavBar from '@/components/AppNavBar.vue';
import AppTabbar from '@/components/AppTabbar.vue';

/** 商城骨架占位 */
export default {
  name: 'Mall',
  components: { AppNavBar, AppTabbar }
};
</script>
