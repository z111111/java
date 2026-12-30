package com.xifeng.fxh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 发送短信验证码请求（契约 3.1）
 */
@Data
public class SmsSendRequest {

    /** 11 位手机号 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
    private String phone;

    /** 场景：login / reset_pwd */
    @NotBlank(message = "场景不能为空")
    private String scene;

    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "terminal|promoter", message = "角色不支持")
    private String role;
}
