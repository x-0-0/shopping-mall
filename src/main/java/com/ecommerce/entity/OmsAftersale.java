package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oms_aftersale")
public class OmsAftersale extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String aftersaleNo;

    private Long orderId;

    private String orderNo;

    private Long userId;

    private Integer type;

    private Integer status;

    private String reason;

    private String remark;

    private BigDecimal amount;

    private Integer refundType;

    private LocalDateTime refundTime;

    private LocalDateTime auditTime;

    private String auditRemark;
}