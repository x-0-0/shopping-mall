package com.ecommerce.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RefundRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String refundNo;

    private Long orderId;

    private String orderNo;

    private Long paymentId;

    private String paymentNo;

    private Long userId;

    private BigDecimal refundAmount;

    private BigDecimal payAmount;

    private Integer refundType;

    private String refundTypeName;

    private Integer refundStatus;

    private String refundStatusName;

    private String thirdPartyRefundNo;

    private LocalDateTime refundTime;

    private String refundReason;

    private LocalDateTime createTime;
}
