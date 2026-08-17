package com.ecommerce.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class PayResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String paymentNo;

    private Long orderId;

    private BigDecimal payAmount;

    private Integer payType;

    private Integer payStatus;

    private String payUrl;

    private String qrCodeUrl;

    private String expireTime;
}
