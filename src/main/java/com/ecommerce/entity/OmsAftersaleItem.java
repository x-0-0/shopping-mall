package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oms_aftersale_item")
public class OmsAftersaleItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long aftersaleId;

    private Long orderItemId;

    private String productName;

    private String productImage;

    private String specValues;

    private BigDecimal price;

    private Integer quantity;

    private BigDecimal totalAmount;
}