<template>
  <div class="fxh-page">
    <app-nav-bar title="我的" :show-back="false" />
    <div class="fxh-page-body">
      <div class="mine-card" v-if="userInfo">
        <div class="mine-card__avatar">{{ initial }}</div>
        <div class="mine-card__info">
          <div class="mine-card__name">{{ userInfo.realName }}</div>
          <div class="mine-card__sub">{{ userInfo.roleName }} · {{ userInfo.maskedPhone }}</div>
        </div>
      </div>
      <van-cell-group inset>
        <van-cell title="切换身份 / 退出登录" is-link :clickable="!loggingOut" @click="onLogout" />
      </van-cell-group>
      <div class="fxh-placeholder">
        <h3 class="fxh-placeholder__title">我的骨架</h3>
        <p>个人信息入口与菜单待后续切片实现</p>
      </div>
    </div>
    <app-tabbar />
  </div>
</template>

<script>
import AppNavBar from '@/components/AppNavBar.vue';
import AppTabbar from '@/components/AppTabbar.vue';
import { Dialog, Toast } from 'vant';
import { logout } from '@/api/auth';

/** 我的骨架占位：仅展示当前登录用户基础信息 */
export default {
  name: 'Mine',
  components: { AppNavBar, AppTabbar },
  data() {
    return { loggingOut: false };
  },
  methods: {
    async onLogout() {
      if (this.loggingOut) return;
      this.loggingOut = true;
      try {
        await Dialog.confirm({ title: '切换身份', message: '确认退出当前账号？' });
      } catch (error) {
        this.loggingOut = false;
        return;
      }
      try {
        await logout();
        await this.$store.dispatch('Logout');
        await this.$router.replace({ name: 'login' });
      } catch (error) {
        if (!error || !error.notified) Toast('退出失败，请稍后重试');
      } finally {
        this.loggingOut = false;
      }
    }
  },
  computed: {
    userInfo() {
      return this.$store.state.userInfo;
    },
    initial() {
      const name = this.userInfo && this.userInfo.realName;
      return name ? name.charAt(0) : '用';
    }
  }
};
</script>

<style>
.mine-card {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 12px;
  padding: 16px;
  border-radius: 10px;
  background: linear-gradient(135deg, var(--fxh-cream), #fff);
}

.mine-card__avatar {
  width: 46px;
  height: 46px;
  line-height: 46px;
  text-align: center;
  border-radius: 50%;
  color: var(--fxh-red);
  background: var(--fxh-gold);
  font-size: 18px;
  font-weight: 600;
}

.mine-card__name {
  font-size: 16px;
  font-weight: 600;
}

.mine-card__sub {
  margin-top: 4px;
  font-size: 12px;
  color: var(--fxh-muted);
}
</style>
