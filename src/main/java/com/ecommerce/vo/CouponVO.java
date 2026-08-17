package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponVO {

    private Long id;

    private String name;

    private Integer type;

    private BigDecimal amount;

    private BigDecimal minPoint;

    private Integer publishCount;

    private Integer useCount;

    private Integer receiveCount;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer useType;

    private String note;

    private Integer enableTime;

    private Integer perLimit;

    private Integer status;

    private LocalDateTime createTime;
}
