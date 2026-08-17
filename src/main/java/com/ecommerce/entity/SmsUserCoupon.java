package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sms_user_coupon")
public class SmsUserCoupon extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long couponId;

    private Long userId;

    private String couponCode;

    private Integer status;

    private LocalDateTime useTime;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long orderId;

    private String orderSn;
}
