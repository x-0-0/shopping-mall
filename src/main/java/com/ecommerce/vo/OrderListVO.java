package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderListVO {

    private Long id;

    private String orderNo;

    private Integer status;

    private BigDecimal payAmount;

    private BigDecimal totalAmount;

    private LocalDateTime createTime;

    private List<OrderItemVO> items;
}
