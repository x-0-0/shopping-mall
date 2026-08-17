package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserCouponVO {

    private Long id;

    private Long couponId;

    private Long userId;

    private String couponCode;

    private Integer status;

    private LocalDateTime useTime;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long orderId;

    private String orderSn;

    private String couponName;

    private BigDecimal amount;

    private BigDecimal minPoint;

    private Integer type;

    private LocalDateTime createTime;
}
