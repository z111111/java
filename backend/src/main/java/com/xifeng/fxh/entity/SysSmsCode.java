package com.xifeng.fxh.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 短信验证码表 sys_sms_code（不存明文，按手机号+场景限流）
 */
@Data
@TableName("sys_sms_code")
public class SysSmsCode implements Serializable {

    @TableId
    private Long id;
    /** 接收手机号 */
    private String phone;
    /** 场景：login-验证码登录，reset_pwd-修改密码 */
    private String scene;
    /** 验证码哈希（BCrypt/SHA-256 加盐） */
    private String codeHash;
    /** 过期时间 */
    private LocalDateTime expireTime;
    /** 是否已使用：0-否，1-是 */
    private Integer used;
    /** 发送来源IP */
    private String sendIp;
    /** 发送时间 */
    private LocalDateTime createTime;
}
