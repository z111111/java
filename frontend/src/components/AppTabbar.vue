<template>
  <div class="fxh-tabbar">
    <div
      v-for="item in tabs"
      :key="item.name"
      class="fxh-tabbar__item"
      :class="{ 'is-active': active === item.name, 'is-scan': item.scan }"
      @click="onSelect(item)"
    >
      <span class="fxh-tabbar__icon" v-html="item.icon" />
      <span v-if="!item.scan" class="fxh-tabbar__label">{{ item.label }}</span>
    </div>
  </div>
</template>

<script>
/** 公共底部 Tabbar：首页、工作台、中间扫码、商城、我的（对应原型 tabbar） */
const ICONS = {
  home: '<svg viewBox="0 0 24 24" fill="none"><path d="M4 10.5 12 4l8 6.5V20a1 1 0 0 1-1 1h-4.5v-5.5h-5V21H5a1 1 0 0 1-1-1v-9.5z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round"/></svg>',
  workbench: '<svg viewBox="0 0 24 24" fill="none"><rect x="3.5" y="3.5" width="7" height="7" rx="1.6" stroke="currentColor" stroke-width="1.7"/><rect x="13.5" y="3.5" width="7" height="7" rx="1.6" stroke="currentColor" stroke-width="1.7"/><rect x="3.5" y="13.5" width="7" height="7" rx="1.6" stroke="currentColor" stroke-width="1.7"/><rect x="13.5" y="13.5" width="7" height="7" rx="1.6" stroke="currentColor" stroke-width="1.7"/></svg>',
  scan: '<svg viewBox="0 0 48 48" fill="none"><path d="M6 17V9a3 3 0 0 1 3-3h8M42 17V9a3 3 0 0 0-3-3h-8M6 31v8a3 3 0 0 0 3 3h8M42 31v8a3 3 0 0 1-3 3h-8" stroke="currentColor" stroke-width="3" stroke-linecap="round"/><path d="M9 24h30" stroke="currentColor" stroke-width="2.8" stroke-linecap="round"/></svg>',
  mall: '<svg viewBox="0 0 24 24" fill="none"><path d="M5 8h14l-1 12H6L5 8z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round"/><path d="M9 8V6a3 3 0 0 1 6 0v2" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/></svg>',
  mine: '<svg viewBox="0 0 24 24" fill="none"><circle cx="12" cy="8" r="3.6" stroke="currentColor" stroke-width="1.7"/><path d="M4.5 20c.6-3.8 3.7-5.8 7.5-5.8s6.9 2 7.5 5.8" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/></svg>'
};

export default {
  name: 'AppTabbar',
  data() {
    return {
      tabs: [
        { name: 'home', label: '首页', icon: ICONS.home },
        { name: 'workbench', label: '工作台', icon: ICONS.workbench },
        { name: 'proScan', label: '扫码', icon: ICONS.scan, scan: true },
        { name: 'mall', label: '商城', icon: ICONS.mall },
        { name: 'mine', label: '我的', icon: ICONS.mine }
      ]
    };
  },
  computed: {
    active() {
      return this.$route.name;
    }
  },
  methods: {
    onSelect(item) {
      if (item.name === this.active) return;
      this.$router.push({ name: item.name });
    }
  }
};
</script>

<style>
.fxh-tabbar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  height: calc(var(--fxh-tabbar-height) + env(safe-area-inset-bottom));
  padding-bottom: env(safe-area-inset-bottom);
  background: #fff;
  border-top: 1px solid var(--fxh-line);
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.04);
}

.fxh-tabbar__item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: var(--fxh-muted);
  cursor: pointer;
}

.fxh-tabbar__item.is-active {
  color: var(--fxh-red);
  font-weight: 600;
}

.fxh-tabbar__icon {
  display: flex;
  width: 22px;
  height: 22px;
}

.fxh-tabbar__icon svg {
  width: 100%;
  height: 100%;
}

.fxh-tabbar__label {
  margin-top: 3px;
  font-size: 10px;
}

.fxh-tabbar__item.is-scan {
  position: relative;
  overflow: visible;
}

.fxh-tabbar__item.is-scan .fxh-tabbar__icon {
  width: 52px;
  height: 52px;
  margin-top: -22px;
  padding: 11px;
  border-radius: 50%;
  color: #fff;
  background: linear-gradient(135deg, var(--fxh-gold), var(--fxh-red));
  box-shadow: 0 4px 12px rgba(194, 16, 43, 0.3);
}
</style>
