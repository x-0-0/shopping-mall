package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartListVO {

    private List<CartVO> items;

    private Integer totalCount;

    private Integer checkedCount;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private BigDecimal payAmount;
}