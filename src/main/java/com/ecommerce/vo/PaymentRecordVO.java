package com.ecommerce.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String paymentNo;

    private Long orderId;

    private String orderNo;

    private Long userId;

    private BigDecimal payAmount;

    private Integer payType;

    private String payTypeName;

    private Integer payStatus;

    private String payStatusName;

    private String thirdPartyTradeNo;

    private LocalDateTime payTime;

    private String subject;

    private LocalDateTime createTime;
}
