package com.xifeng.fxh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改名称请求（契约 3.5）
 */
@Data
public class UpdateProfileRequest {

    /** 1～32 个字符 */
    @NotBlank(message = "名称不能为空")
    @Size(min = 1, max = 32, message = "名称长度须为 1～32 个字符")
    private String realName;
}
