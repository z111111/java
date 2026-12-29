<template>
  <div class="fxh-page">
    <app-nav-bar title="修改名称" />
    <div class="fxh-page-body fxh-page-body--plain">
      <div class="fxh-placeholder">
        <h3 class="fxh-placeholder__title">修改名称骨架</h3>
        <p>对应契约 PUT /account/profile，表单逻辑待后续切片实现</p>
      </div>
    </div>
  </div>
</template>

<script>
import AppNavBar from '@/components/AppNavBar.vue';

/** 修改名称骨架占位 */
export default {
  name: 'Profile',
  components: { AppNavBar }
};
</script>
