package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderConfirmVO {

    private List<OrderItemVO> skuList;

    private AddressVO address;

    private List<UserCouponVO> couponList;

    private Long couponId;

    private BigDecimal totalAmount;

    private BigDecimal freightAmount;

    private BigDecimal discountAmount;

    private BigDecimal payAmount;
}
