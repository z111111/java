<template>
  <van-nav-bar
    :title="title"
    :left-arrow="showBack"
    :border="border"
    @click-left="onBack"
  >
    <template #right>
      <slot name="right" />
    </template>
  </van-nav-bar>
</template>

<script>
/** 公共导航栏：对应原型 navHTML(title, back, extra) */
export default {
  name: 'AppNavBar',
  props: {
    title: { type: String, default: '' },
    showBack: { type: Boolean, default: true },
    border: { type: Boolean, default: true }
  },
  methods: {
    onBack() {
      if (this.$listeners.back) {
        this.$emit('back');
      } else if (this.$route.name !== 'home') {
        this.$router.back();
      }
    }
  }
};
</script>
