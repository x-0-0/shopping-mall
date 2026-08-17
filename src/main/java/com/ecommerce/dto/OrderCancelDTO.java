package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class OrderCancelDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    private String reason;
}
