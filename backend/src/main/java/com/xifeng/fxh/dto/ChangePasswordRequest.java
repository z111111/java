package com.xifeng.fxh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改密码请求（契约 3.6）
 */
@Data
public class ChangePasswordRequest {

    /** 须与当前登录账号手机号一致 */
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /** 场景 reset_pwd，5 分钟内有效 */
    @NotBlank(message = "验证码不能为空")
    private String smsCode;

    /** 8～20 位，含大小写字母 + 数字 + 特殊字符 */
    @NotBlank(message = "新密码不能为空")
    @Size(min = 8, max = 20, message = "新密码长度须为 8～20 位")
    private String newPassword;

    /** 须与 newPassword 一致，否则 40001 */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
}
