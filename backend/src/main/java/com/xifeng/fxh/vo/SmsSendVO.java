package com.xifeng.fxh.vo;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 发送短信验证码响应（契约 3.1 data）
 */
@Data
public class SmsSendVO {

    /** 冷却秒数：60 */
    private Long cooldown;
    /** 验证码有效期（秒）：300 */
    private Long expireIn;

    /** 仅本机开发联调接口回显，不写日志。 */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String devCode;
}
