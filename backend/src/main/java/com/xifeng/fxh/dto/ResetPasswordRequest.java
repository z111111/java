package com.xifeng.fxh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ResetPasswordRequest extends ChangePasswordRequest {
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "terminal|promoter", message = "角色不支持")
    private String role;
}
