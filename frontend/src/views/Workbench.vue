<template>
  <div class="fxh-page">
    <app-nav-bar title="工作台" :show-back="false" />
    <div class="fxh-page-body">
      <div class="fxh-placeholder">
        <h3 class="fxh-placeholder__title">工作台骨架</h3>
        <p>终端作业与促销员作业入口待后续切片实现</p>
      </div>
    </div>
    <app-tabbar />
  </div>
</template>

<script>
import AppNavBar from '@/components/AppNavBar.vue';
import AppTabbar from '@/components/AppTabbar.vue';

/** 工作台骨架占位 */
export default {
  name: 'Workbench',
  components: { AppNavBar, AppTabbar }
};
</script>
