<template>
  <div class="fxh-page">
    <div class="fxh-home-header">凤香荟 · 首页</div>
    <div class="fxh-page-body">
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

/** 首页骨架占位 */
export default {
  name: 'Home',
  components: { AppTabbar }
};
</script>

<style>
.fxh-home-header {
  padding: 14px 16px;
  color: #fff;
  font-size: 17px;
  font-weight: 600;
  background: linear-gradient(135deg, var(--fxh-red), var(--fxh-gold-deep));
}
</style>
