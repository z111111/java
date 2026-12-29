/** 契约错误码 → 统一 Toast 文案 */
export const ERROR_MESSAGES = {
  0: 'success',
  40001: '参数校验失败',
  40002: '手机号格式错误',
  40003: '角色与账号不匹配',
  40101: '账号或密码错误',
  40102: '未登录或 jwt 失效',
  40103: '验证码错误',
  40104: '验证码已过期',
  40301: '账号未开通或已停用',
  40302: '请先阅读并同意《用户隐私协议》',
  40901: '账号已存在',
  42901: '操作过于频繁',
  50001: '系统异常'
};

export function getErrorMessage(code, message) {
  return message || ERROR_MESSAGES[code] || ERROR_MESSAGES[50001];
}
