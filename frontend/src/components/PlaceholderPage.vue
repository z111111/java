<template>
  <div class="fxh-page">
    <app-nav-bar :title="title" />
    <div class="fxh-page-body fxh-page-body--plain">
      <div class="fxh-placeholder">
        <h3 class="fxh-placeholder__title">{{ title }}</h3>
        <p>页面骨架占位，业务逻辑待后续切片实现</p>
      </div>
    </div>
  </div>
</template>

<script>
import AppNavBar from '@/components/AppNavBar.vue';

/** 未实现业务页面的统一占位组件 */
export default {
  name: 'PlaceholderPage',
  components: { AppNavBar },
  computed: {
    title() {
      return (this.$route.meta && this.$route.meta.title) || '功能开发中';
    }
  }
};
</script>
