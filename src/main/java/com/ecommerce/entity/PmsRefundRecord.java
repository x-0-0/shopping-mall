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
@TableName("pms_refund_record")
public class PmsRefundRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String refundNo;

    private Long orderId;

    private String orderNo;

    private Long paymentId;

    @TableField("pay_no")
    private String paymentNo;

    private Long userId;

    private BigDecimal refundAmount;

    private BigDecimal payAmount;

    private Integer refundType;

    @TableField("status")
    private Integer refundStatus;

    private String thirdPartyRefundNo;

    private LocalDateTime refundTime;

    private String refundReason;

    private String extraInfo;
}
