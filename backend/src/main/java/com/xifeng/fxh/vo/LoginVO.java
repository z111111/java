package com.xifeng.fxh.vo;

import lombok.Data;

/**
 * 登录响应（契约 3.2 data）
 */
@Data
public class LoginVO {

    private String token;
    private Long expireIn;
    private UserInfoVO user;
}
