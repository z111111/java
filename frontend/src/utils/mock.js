/**
 * 原型 ROLE 示例数据（来源：docs/prototype/fxh/app.js 第 73～76 行）
 * 仅在 VUE_APP_MOCK=true 时供 api/auth.js 使用，便于与后端并行开发
 */
export const ROLE = {
  terminal: {
    name: '张建军',
    org: '宝鸡市凤翔区西凤酒旗舰店',
    tag: '终端门店',
    initial: '张',
    phone: '13219745932',
    code: 'ZD000128',
    terminal: '西凤酒凤翔旗舰店'
  },
  promoter: {
    name: '测试促销员01',
    org: '陕西西凤酒营销管理公司 · 宝鸡片区',
    tag: '促销员',
    initial: '促',
    phone: '15808211731',
    code: 'YXY0007',
    terminal: '宝鸡凤香酒店',
    dealer: '陕西凤香商贸烟酒店'
  }
};

/** 原型 ROLE → 契约 user 对象 */
export function mockUser(role) {
  const r = ROLE[role] || ROLE.terminal;
  return {
    userId: role === 'promoter' ? 2 : 1,
    userCode: r.code,
    phone: r.phone,
    maskedPhone: r.phone.slice(0, 3) + '****' + r.phone.slice(7),
    realName: r.name,
    role: role === 'promoter' ? 'promoter' : 'terminal',
    roleName: r.tag,
    orgName: r.org,
    terminalName: r.terminal || null,
    dealerName: r.dealer || null,
    agreementVersion: 'V1.0'
  };
}

/** 生成仅用于本地联调的 mock jwt */
export function mockToken(role) {
  return 'mock-jwt-' + (role === 'promoter' ? 'promoter' : 'terminal') + '-' + Date.now();
}

/** 以 Promise 返回 mock 结果，保持与真实接口一致的调用方式 */
export function mockResolve(data) {
  return Promise.resolve(data);
}

/** 以契约错误码拒绝，便于前端联调统一错误处理 */
export function mockReject(code, message) {
  return Promise.reject({ code, message });
}
