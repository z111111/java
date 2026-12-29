package com.xifeng.fxh.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 促销员信息表 promoter_info（促销员角色专属）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("promoter_info")
public class PromoterInfo extends BaseEntity {

    @TableId
    private Long id;
    /** 关联 sys_user.id */
    private Long userId;
    /** 促销员编码 */
    private String promoterCode;
    /** 所属组织 */
    private String orgName;
    /** 所属片区 */
    private String regionName;
    /** 关联经销商ID（只读） */
    private Long dealerId;
    /** 关联终端ID（只读） */
    private Long terminalId;
    /** 状态：active-正常，disabled-停用 */
    private String status;
}
