package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PromotionAddDTO {

    private Long id;

    @NotBlank(message = "活动名称不能为空")
    private String name;

    @NotNull(message = "活动类型不能为空")
    private Integer type;

    private String ruleJson;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    private Integer status;

    private Integer sort;
}
