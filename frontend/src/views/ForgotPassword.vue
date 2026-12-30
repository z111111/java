<template>
  <div class="fxh-page">
    <app-nav-bar title="忘记密码" @back="backToLogin" />
    <div class="fxh-page-body reset-password">
      <h2>找回登录密码</h2>
      <p class="reset-password__hint">使用账号绑定的手机号验证身份</p>
      <van-radio-group v-model="role" direction="horizontal" :disabled="busy" class="reset-password__roles">
        <van-radio name="terminal" checked-color="#c8102e">终端用户</van-radio>
        <van-radio name="promoter" checked-color="#c8102e">促销员</van-radio>
      </van-radio-group>
      <van-field v-model="phone" label="手机号" type="tel" maxlength="11" :disabled="busy" placeholder="请输入绑定手机号" />
      <van-field v-model="smsCode" label="验证码" type="digit" maxlength="6" :disabled="saving" placeholder="请输入6位验证码">
        <template #button>
          <van-button size="small" :disabled="busy || remaining > 0" :loading="sending" @click="sendCode">
            {{ remaining > 0 ? remaining + '秒后重试' : '获取验证码' }}
          </van-button>
        </template>
      </van-field>
      <van-notice-bar v-if="devCode" class="reset-password__local" wrapable :scrollable="false">
        本地联调验证码：{{ devCode }}，5分钟内有效，不会发送真实短信。
      </van-notice-bar>
      <van-field v-model="newPassword" label="新密码" type="password" maxlength="20" :disabled="saving" placeholder="请输入新密码" autocomplete="new-password" />
      <van-field v-model="confirmPassword" label="确认密码" type="password" maxlength="20" :disabled="saving" placeholder="请再次输入新密码" autocomplete="new-password" />
      <p class="reset-password__hint">密码须为8～20位，包含大小写字母、数字和特殊字符。</p>
      <van-button block type="danger" :loading="saving" :disabled="busy" @click="submit">重置密码</van-button>
      <van-button block plain class="reset-password__back" :disabled="busy" @click="backToLogin">返回登录</van-button>
    </div>
  </div>
</template>

<script>
import { Toast } from 'vant';
import AppNavBar from '@/components/AppNavBar.vue';
import { sendSmsCode, resetPassword } from '@/api/auth';
import { getErrorMessage } from '@/utils/errorCode';

export default {
  name: 'ForgotPassword',
  components: { AppNavBar },
  data() {
    const query = this.$route.query;
    return {
      role: query.role === 'promoter' ? 'promoter' : 'terminal',
      phone: query.phone || '', smsCode: '', newPassword: '', confirmPassword: '',
      sending: false, saving: false, remaining: 0, devCode: '', deadline: 0, timer: null
    };
  },
  computed: {
    busy() { return this.sending || this.saving; }
  },
  watch: {
    phone() { this.devCode = ''; this.smsCode = ''; },
    role() { this.devCode = ''; this.smsCode = ''; }
  },
  beforeDestroy() {
    clearInterval(this.timer);
  },
  methods: {
    validPhone() {
      this.phone = this.phone.trim();
      if (!/^1[3-9][0-9]{9}$/.test(this.phone)) {
        Toast('请输入正确的手机号');
        return false;
      }
      return true;
    },
    showError(error) {
      if (!error || !error.notified) Toast(getErrorMessage(error && error.code, error && error.message));
    },
    async sendCode() {
      if (this.busy || this.remaining > 0 || !this.validPhone()) return;
      this.sending = true;
      this.devCode = '';
      this.smsCode = '';
      try {
        const result = await sendSmsCode(this.phone, 'reset_pwd', this.role);
        this.devCode = result.devCode || '';
        this.deadline = Date.now() + result.cooldown * 1000;
        this.remaining = result.cooldown;
        clearInterval(this.timer);
        this.timer = setInterval(() => {
          this.remaining = Math.max(0, Math.ceil((this.deadline - Date.now()) / 1000));
          if (!this.remaining) clearInterval(this.timer);
        }, 1000);
        Toast(this.devCode ? '本地验证码已生成' : '验证码已发送');
      } catch (error) {
        this.showError(error);
      } finally {
        this.sending = false;
      }
    },
    async submit() {
      if (this.busy || !this.validPhone()) return;
      if (!/^[0-9]{6}$/.test(this.smsCode)) return Toast('请输入6位验证码');
      if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9])[!-~]{8,20}$/.test(this.newPassword)) {
        return Toast('密码须为8～20位，包含大小写字母、数字和特殊字符');
      }
      if (this.newPassword !== this.confirmPassword) return Toast('两次输入的密码不一致');
      this.saving = true;
      try {
        await resetPassword({ phone: this.phone, role: this.role, smsCode: this.smsCode,
          newPassword: this.newPassword, confirmPassword: this.confirmPassword });
        this.newPassword = '';
        this.confirmPassword = '';
        this.smsCode = '';
        this.devCode = '';
        this.$store.commit('CLEAR_AUTH');
        Toast.success('密码已重置，请重新登录');
        await this.$router.replace({ name: 'login' });
      } catch (error) {
        this.showError(error);
      } finally {
        this.saving = false;
      }
    },
    backToLogin() {
      if (!this.busy) this.$router.replace({ name: 'login' });
    }
  }
};
</script>

<style scoped>
.reset-password { padding: 24px 16px; }
.reset-password h2 { margin: 0 0 8px; font-size: 22px; }
.reset-password__hint { color: #969799; font-size: 12px; line-height: 1.7; }
.reset-password__roles { margin: 24px 0 16px; }
.reset-password__local { margin: 12px 0; }
.reset-password__back { margin-top: 12px; }
</style>
