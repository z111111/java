package com.xifeng.fxh.vo;

import lombok.Data;

/**
 * 发送短信验证码响应（契约 3.1 data）
 */
@Data
public class SmsSendVO {

    /** 冷却秒数：60 */
    private Long cooldown;
    /** 验证码有效期（秒）：300 */
    private Long expireIn;
}
