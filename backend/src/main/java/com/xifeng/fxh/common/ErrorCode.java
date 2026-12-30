package com.xifeng.fxh.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举，逐条对应《fxh-slice1-auth-contract.md》中的 13 个错误码
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(200, "success"),
    PARAM_INVALID(40001, "参数校验失败"),
    PHONE_INVALID(40002, "手机号格式错误"),
    ROLE_NOT_MATCH(40003, "角色与账号不匹配"),
    ACCOUNT_OR_PASSWORD_ERROR(40101, "账号或密码错误"),
    UNAUTHORIZED(40102, "未登录或 jwt 失效"),
    SMS_CODE_ERROR(40103, "验证码错误"),
    SMS_CODE_EXPIRED(40104, "验证码已过期"),
    ACCOUNT_DISABLED(40301, "账号未开通或已停用"),
    AGREEMENT_REQUIRED(40302, "请先阅读并同意《用户隐私协议》"),
    ACCOUNT_EXISTS(40901, "账号已存在"),
    TOO_FREQUENT(42901, "操作过于频繁"),
    SYSTEM_ERROR(50001, "系统异常");

    private final int code;
    private final String message;
}
