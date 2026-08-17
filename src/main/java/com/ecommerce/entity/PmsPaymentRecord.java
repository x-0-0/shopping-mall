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
@TableName("pms_payment_record")
public class PmsPaymentRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableField("pay_no")
    private String paymentNo;

    private Long orderId;

    private String orderNo;

    private Long userId;

    @TableField("amount")
    private BigDecimal payAmount;

    private Integer payType;

    @TableField("status")
    private Integer payStatus;

    private String thirdPartyTradeNo;

    private LocalDateTime payTime;

    private String subject;

    private String notifyUrl;

    private String returnUrl;

    private String extraInfo;
}
