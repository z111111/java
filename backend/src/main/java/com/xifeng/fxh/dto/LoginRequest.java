package com.xifeng.fxh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 登录请求（契约 3.2）
 */
@Data
public class LoginRequest {

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9][0-9]{9}$", message = "手机号格式错误")
    private String phone;

    /** password / sms */
    @NotBlank(message = "登录方式不能为空")
    @Pattern(regexp = "password|sms", message = "登录方式不支持")
    private String loginType;

    /** loginType=password 时必填 */
    @Size(max = 72, message = "密码长度不合法")
    private String password;

    /** loginType=sms 时必填，场景 login */
    private String smsCode;

    /** terminal / promoter */
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "terminal|promoter", message = "角色不支持")
    private String role;

    /** 必须为 true，否则 40302 */

    private Boolean agreementAccepted;
}
