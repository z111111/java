package com.xifeng.fxh.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户主表 sys_user
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    @TableId
    private Long id;
    /** 用户编码：终端 ZD000128 / 促销员 YXY0007 */
    private String userCode;
    /** 手机号（登录账号，唯一） */
    private String phone;
    /** 密码哈希（BCrypt） */
    private String passwordHash;
    /** 密码重置后递增，使此前签发的 token 失效。 */
    private Long tokenVersion;
    /** 姓名/名称（个人中心可修改） */
    private String realName;
    /** 角色：terminal-终端门店，promoter-促销员 */
    private String role;
    /** 账号状态：pending-待开通，active-正常，disabled-停用 */
    private String status;
    /** 已同意的《用户隐私协议》版本 */
    private String agreementVersion;
    /** 同意隐私协议时间 */
    private LocalDateTime agreeTime;
    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;
    /** 最后登录IP */
    private String lastLoginIp;
    /** 备注 */
    private String remark;
}
