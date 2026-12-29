package com.xifeng.fxh.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 终端门店信息表 terminal_info（终端角色专属）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("terminal_info")
public class TerminalInfo extends BaseEntity {

    @TableId
    private Long id;
    /** 关联 sys_user.id */
    private Long userId;
    /** 终端编码 */
    private String terminalCode;
    /** 终端名称 */
    private String terminalName;
    /** 所属组织 */
    private String orgName;
    /** 上游经销商ID */
    private Long dealerId;
    private String province;
    private String city;
    private String district;
    private String address;
    private String contactName;
    private String contactPhone;
    /** 状态：active-正常，disabled-停用 */
    private String status;
}
