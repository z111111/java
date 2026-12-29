package com.xifeng.fxh.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 经销商基础表 base_dealer
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_dealer")
public class BaseDealer extends BaseEntity {

    @TableId
    private Long id;
    /** 经销商编码 */
    private String dealerCode;
    /** 经销商名称 */
    private String dealerName;
    /** 状态：active-正常，disabled-停用 */
    private String status;
}
