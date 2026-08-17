package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sms_coupon")
public class SmsCoupon extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String name;

    private Integer type;

    @TableField("discount_value")
    private BigDecimal amount;

    @TableField("min_amount")
    private BigDecimal minPoint;

    @TableField("total_count")
    private Integer publishCount;

    @TableField("used_count")
    private Integer useCount;

    private Integer receiveCount;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @TableField("use_scope")
    private Integer useType;

    @TableField("per_user_limit")
    private Integer perLimit;

    private Integer status;
}
