package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class OrderCreateDTO {

    @NotEmpty(message = "商品列表不能为空")
    private List<OrderItemDTO> skuList;

    @NotNull(message = "地址ID不能为空")
    private Long addressId;

    private Long couponId;

    private String remark;

    private String token;
}
