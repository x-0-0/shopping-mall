package com.ecommerce.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class PayOrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String paymentNo;

    private Long orderId;

    private String orderNo;

    private BigDecimal payAmount;

    private Integer payType;

    private Integer payStatus;

    private String subject;

    private Map<String, Object> payParams;

    private String payUrl;

    private String qrCodeUrl;

    private LocalDateTime expireTime;
}
