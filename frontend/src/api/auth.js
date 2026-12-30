import request from '@/utils/request';
import { getUserInfo, setUserInfo, clearAuth } from '@/utils/auth';
import { ROLE, mockUser, mockToken, mockResolve, mockReject } from '@/utils/mock';

/** Mock 开关：true 时返回原型 ROLE 示例数据，不请求后端 */
const USE_MOCK = process.env.VUE_APP_MOCK === 'true';

/** 1. 发送短信验证码（契约 3.1） */
export function sendSmsCode(phone, scene, role) {
  if (USE_MOCK && scene !== 'reset_pwd') {
    if (!/^1[3-9]\d{9}$/.test(phone || '')) {
      return mockReject(40002, '手机号格式错误');
    }
    return mockResolve({ cooldown: 60, expireIn: 300 });
  }
  return request.post('/auth/sms/send', { phone, scene, role });
}

export function resetPassword(params) {
  return request.post('/auth/reset-password', params);
}

/** 2. 登录（契约 3.2） */
export function login(params) {
  if (USE_MOCK) {
    if (!params.agreementAccepted) {
      return mockReject(40302, '请先阅读并同意《用户隐私协议》');
    }
    if (!ROLE[params.role]) {
      return mockReject(40003, '角色与账号不匹配');
    }
    return mockResolve({
      token: mockToken(params.role),
      expireIn: 7200,
      user: mockUser(params.role)
    });
  }
  return request.post('/auth/login', params);
}

/** 3. 退出登录（契约 3.3） */
export function logout() {
  if (USE_MOCK) {
    clearAuth();
    return mockResolve({});
  }
  return request.post('/auth/logout');
}

/** 4. 获取当前用户信息（契约 3.4） */
export function getMe() {
  if (USE_MOCK) {
    const user = getUserInfo();
    return user ? mockResolve(user) : mockReject(40102, '未登录或 jwt 失效');
  }
  return request.get('/auth/me');
}

/** 5. 修改名称（契约 3.5） */
export function updateProfile(realName) {
  if (USE_MOCK) {
    const user = getUserInfo();
    if (user) {
      setUserInfo({ ...user, realName });
    }
    return mockResolve({ realName });
  }
  return request.put('/account/profile', { realName });
}

/** 6. 修改密码（契约 3.6） */
export function changePassword(params) {
  if (USE_MOCK) {
    if (params.newPassword !== params.confirmPassword) {
      return mockReject(40001, '两次输入的密码不一致');
    }
    return mockResolve({});
  }
  return request.post('/account/change-password', params);
}
