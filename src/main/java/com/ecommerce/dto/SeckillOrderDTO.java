package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class SeckillOrderDTO {

    @NotNull(message = "秒杀商品ID不能为空")
    private Long seckillSkuId;

    private Integer quantity;
}
