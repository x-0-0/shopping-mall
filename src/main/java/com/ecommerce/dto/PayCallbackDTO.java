package com.ecommerce.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class PayCallbackDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String paymentNo;

    private String orderNo;

    private String thirdPartyTradeNo;

    private BigDecimal payAmount;

    private Integer payStatus;

    private String payTime;

    private String sign;

    private String extraInfo;
}
