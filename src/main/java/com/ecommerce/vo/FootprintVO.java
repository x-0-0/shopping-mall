package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FootprintVO {

    private Long id;

    private Long userId;

    private Long productId;

    private String productName;

    private String productPic;

    private BigDecimal productPrice;

    private LocalDateTime createTime;
}
