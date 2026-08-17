package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class OrderItemDTO {

    @NotNull(message = "skuId不能为空")
    private Long skuId;

    @NotNull(message = "数量不能为空")
    private Integer quantity;
}
