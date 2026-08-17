package com.ecommerce.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("订单项VO")
public class OrderItemVO {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("订单项ID")
    private Long id;

    @ApiModelProperty("SKU ID")
    private Long skuId;

    @ApiModelProperty("SPU ID")
    private Long spuId;

    @ApiModelProperty("商品名称")
    private String skuName;

    @ApiModelProperty("商品图片")
    private String skuPic;

    @ApiModelProperty("规格属性")
    private String skuSpec;

    @ApiModelProperty("商品单价")
    private BigDecimal price;

    @ApiModelProperty("购买数量")
    private Integer quantity;

    @ApiModelProperty("商品总金额")
    private BigDecimal totalAmount;
}
