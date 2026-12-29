package com.xifeng.fxh.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 登录日志表 sys_login_log（用于风控与问题追溯）
 */
@Data
@TableName("sys_login_log")
public class SysLoginLog implements Serializable {

    @TableId
    private Long id;
    /** 用户ID（登录失败且手机号不存在时为空） */
    private Long userId;
    /** 登录手机号 */
    private String phone;
    /** 登录角色：terminal / promoter */
    private String role;
    /** 登录方式：password-密码，sms-验证码 */
    private String loginType;
    /** 登录IP */
    private String ip;
    /** 客户端标识 */
    private String userAgent;
    /** 结果：success-成功，fail-失败 */
    private String result;
    /** 失败原因 */
    private String failReason;
    /** 登录时间 */
    private LocalDateTime loginTime;
}
