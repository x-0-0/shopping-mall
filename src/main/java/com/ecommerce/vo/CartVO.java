package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartVO {

    private Long id;

    private Long spuId;

    private Long skuId;

    private String productName;

    private String productImage;

    private String specValues;

    private BigDecimal price;

    private Integer quantity;

    private Integer stock;

    private Integer checked;

    private BigDecimal totalAmount;

    private Boolean isValid;
}