package com.xifeng.fxh.vo;

import lombok.Data;

/**
 * 用户信息响应（契约 3.2 user / 3.4 data）
 */
@Data
public class UserInfoVO {

    private Long userId;
    private String userCode;
    private String phone;
    /** 对外返回脱敏手机号：132****5932 */
    private String maskedPhone;
    private String realName;
    /** terminal / promoter */
    private String role;
    private String roleName;
    private String orgName;
    /** 仅终端角色有值 */
    private String terminalName;
    /** 仅促销员角色有值 */
    private String dealerName;
    private String agreementVersion;
}
