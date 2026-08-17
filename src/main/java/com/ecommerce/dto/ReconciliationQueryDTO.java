package com.ecommerce.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ReconciliationQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String orderNo;

    private String refundNo;

    private Integer payType;

    private Integer payStatus;

    private Integer refundStatus;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
