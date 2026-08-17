package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponAddDTO {

    @NotBlank(message = "优惠券名称不能为空")
    private String name;

    @NotNull(message = "优惠券类型不能为空")
    private Integer type;

    @NotNull(message = "优惠金额不能为空")
    private BigDecimal amount;

    @NotNull(message = "使用门槛不能为空")
    private BigDecimal minPoint;

    @NotNull(message = "发行数量不能为空")
    private Integer publishCount;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    private Integer useType;

    private String note;

    private Integer enableTime;

    private Integer perLimit;

    private Integer status;
}
