package com.ecommerce.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ReconciliationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate date;

    private Integer paymentCount;

    private BigDecimal paymentAmount;

    private Integer refundCount;

    private BigDecimal refundAmount;

    private BigDecimal netAmount;
}
