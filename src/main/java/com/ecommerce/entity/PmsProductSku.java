package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_product_sku")
public class PmsProductSku extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long spuId;

    private String skuName;

    private String specValues;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer stock;

    private Integer lockStock;

    private String image;

    private Integer status;

    public String getName() {
        return this.skuName;
    }
}
