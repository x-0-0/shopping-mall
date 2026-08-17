package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponUpdateDTO {

    @NotNull(message = "优惠券ID不能为空")
    private Long id;

    private String name;

    private Integer type;

    private BigDecimal amount;

    private BigDecimal minPoint;

    private Integer publishCount;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer useType;

    private String note;

    private Integer enableTime;

    private Integer perLimit;

    private Integer status;
}
