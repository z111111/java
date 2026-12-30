package com.xifeng.fxh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 修改密码请求（契约 3.6）
 */
@Data
public class ChangePasswordRequest {

    /** 须与当前登录账号手机号一致 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9][0-9]{9}$", message = "手机号格式错误")
    private String phone;

    /** 场景 reset_pwd，5 分钟内有效 */
    @NotBlank(message = "验证码不能为空")
    @Pattern(regexp = "[0-9]{6}", message = "验证码须为6位数字")
    private String smsCode;

    /** 8～20 位，含大小写字母 + 数字 + 特殊字符 */
    @NotBlank(message = "新密码不能为空")
    @Size(min = 8, max = 20, message = "新密码长度须为 8～20 位")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9])[!-~]{8,20}$",
            message = "新密码须为8～20位，包含大小写字母、数字和特殊字符")
    private String newPassword;

    /** 须与 newPassword 一致，否则 40001 */
    @NotBlank(message = "确认密码不能为空")
    @Size(max = 20, message = "确认密码长度不合法")
    private String confirmPassword;
}
