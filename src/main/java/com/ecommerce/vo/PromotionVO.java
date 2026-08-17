package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PromotionVO {

    private Long id;

    private String name;

    private Integer type;

    private String ruleJson;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer status;

    private Integer sort;

    private LocalDateTime createTime;
}
