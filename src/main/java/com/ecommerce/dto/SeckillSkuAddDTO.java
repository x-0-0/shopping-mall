package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class SeckillSkuAddDTO {

    private Long id;

    @NotNull(message = "活动ID不能为空")
    private Long activityId;

    @NotNull(message = "SKU ID不能为空")
    private Long skuId;

    private Long spuId;

    private String skuName;

    private String skuPic;

    @NotNull(message = "秒杀价格不能为空")
    private BigDecimal seckillPrice;

    private BigDecimal originalPrice;

    @NotNull(message = "库存不能为空")
    private Integer stock;

    private Integer sort;
}
