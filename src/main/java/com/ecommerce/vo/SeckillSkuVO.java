package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SeckillSkuVO {

    private Long id;

    private Long activityId;

    private Long skuId;

    private Long spuId;

    private Long productId;

    private String name;

    private String image;

    private String skuSpec;

    private String skuName;

    private String skuPic;

    private BigDecimal seckillPrice;

    private BigDecimal originalPrice;

    private Integer stock;

    private Integer totalStock;

    private Integer soldCount;

    private Integer sort;

    private BigDecimal discountAmount;

    private String discountPercent;
}
