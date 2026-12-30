<template>
  <div class="login-page">
    <div class="login-brand">
      <div class="login-brand__cn">凤香荟</div>
      <div class="login-brand__line" />
      <div class="login-brand__en">FENG XIANG HUI · 西凤酒</div>
    </div>

    <div class="login-card">
      <div class="role-switch">
        <div
          class="role-switch__item"
          :class="{ 'is-on': role === 'terminal' }"
          @click="switchRole('terminal')"
        >终端登录</div>
        <div
          class="role-switch__item"
          :class="{ 'is-on': role === 'promoter' }"
          @click="switchRole('promoter')"
        >促销员登录<em>平台</em></div>
      </div>
      <div class="role-hint">
        <template v-if="role === 'terminal'"><b>终端用户</b>：门店老板 / 店员，查看权益并完成签收、兑付</template>
        <template v-else><b>促销员</b>：品牌业务人员，进入促销员作业平台</template>
      </div>

      <van-field v-model="phone" type="tel" maxlength="11" :disabled="loading" label="手机号" placeholder="请输入手机号" :border="false" />
      <van-field v-model="password" type="password" :disabled="loading" label="密码" placeholder="请输入密码" :border="false" />

      <div class="login-assist">
        <span @click="tip('验证码登录待实现')">验证码登录</span>
        <a href="#/forgot-password" @click.prevent="onForgotPassword">忘记密码？</a>
      </div>
      <button class="fxh-primary-btn" :disabled="loading" @click="onLogin">
        {{ loading ? '登录中...' : '登 录' }}
      </button>
    </div>

    <div class="login-bottom">
      <div class="login-divider" @click="tip('账号申请请联系业务人员')">
        {{ role === 'terminal' ? '终端账号申请' : '促销员账号申请' }}
      </div>
      <div class="login-slogan">中国红 · 红西凤</div>
      <van-checkbox v-model="agree" :disabled="loading" class="login-agree">
        我已阅读并同意<a @click.stop="tip('《用户隐私协议》待补充')">《用户隐私协议》</a>
      </van-checkbox>
      <div class="login-foot">本小程序仅限内部人员使用</div>
    </div>
  </div>
</template>

<script>
import { Toast } from 'vant';
import { login } from '@/api/auth';
import { getErrorMessage } from '@/utils/errorCode';

/** 终端与促销员密码登录 */
export default {
  name: 'Login',
  data() {
    return {
      role: 'terminal',
      phone: '',
      password: '',
      agree: false,
      loading: false
    };
  },
  methods: {
    onForgotPassword() {
      if (this.loading) return;
      this.password = '';
      this.$router.push({ name: 'forgotPassword', query: { phone: this.phone.trim(), role: this.role } });
    },
    switchRole(role) {
      if (this.loading) return;
      this.role = role;
      this.password = '';
    },
    tip(text) {
      Toast(text);
    },
    async onLogin() {
      if (this.loading) return;
      if (!this.agree) return Toast(getErrorMessage(40302));
      this.phone = this.phone.trim();
      if (!/^1[3-9][0-9]{9}$/.test(this.phone)) return Toast(getErrorMessage(40002));
      if (!this.password) return Toast('请输入密码');
      this.loading = true;
      try {
        const res = await login({
          phone: this.phone,
          loginType: 'password',
          password: this.password,
          role: this.role,
          agreementAccepted: this.agree
        });
        await this.$store.dispatch('LoginSuccess', res);
        this.password = '';
        await this.$router.replace({ name: 'home' });
      } catch (err) {
        if (!err || !err.notified) {
          Toast(getErrorMessage(err && err.code, err && err.message));
        }
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>

<style>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  padding: 44px 24px 20px;
  background: linear-gradient(180deg, var(--fxh-cream) 0%, #fff 52%, var(--fxh-cream) 100%);
}

.login-brand {
  text-align: center;
  margin-bottom: 36px;
}

.login-brand__cn {
  color: var(--fxh-red);
  font-size: 34px;
  font-weight: 700;
  letter-spacing: 8px;
}

.login-brand__line {
  width: 76px;
  height: 2px;
  margin: 8px auto;
  background: linear-gradient(90deg, transparent, var(--fxh-gold-deep), transparent);
}

.login-brand__en {
  color: var(--fxh-gold-deep);
  font-size: 10px;
  letter-spacing: 2px;
}

.login-card {
  padding: 18px 18px 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 28px rgba(194, 16, 43, 0.08);
}

.role-switch {
  display: flex;
  padding: 3px;
  border-radius: 8px;
  background: var(--fxh-paper);
}

.role-switch__item {
  flex: 1;
  padding: 10px 0;
  text-align: center;
  font-size: 14px;
  color: var(--fxh-ink-2);
  cursor: pointer;
}

.role-switch__item.is-on {
  border-radius: 6px;
  background: var(--fxh-red);
  color: #fff;
  font-weight: 600;
}

.role-switch__item em {
  margin-left: 4px;
  font-size: 10px;
  font-style: normal;
  opacity: 0.8;
}

.role-hint {
  margin: 12px 2px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--fxh-muted);
}

.role-hint b {
  color: var(--fxh-ink);
}

.login-assist {
  display: flex;
  justify-content: space-between;
  margin: 8px 2px 20px;
  font-size: 12px;
  color: var(--fxh-red);
}

.login-assist .forgot {
  color: var(--fxh-muted);
}

.login-bottom {
  margin-top: auto;
  text-align: center;
}

.login-divider {
  margin: 24px 0 60px;
  font-size: 12px;
  color: var(--fxh-ink-2);
}

.login-slogan {
  margin-bottom: 18px;
  color: var(--fxh-gold-deep);
  font-size: 16px;
  letter-spacing: 4px;
}

.login-agree {
  justify-content: center;
  font-size: 12px;
  color: var(--fxh-ink-2);
}

.login-agree a {
  color: var(--fxh-red);
}

.login-foot {
  margin-top: 14px;
  font-size: 11px;
  color: var(--fxh-muted);
}
</style>
