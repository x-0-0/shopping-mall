package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderReturnVO {

    private Long id;

    private Long orderId;

    private String orderNo;

    private Long orderItemId;

    private Long skuId;

    private String skuName;

    private String skuPic;

    private String skuAttrs;

    private Integer skuQuantity;

    private BigDecimal returnAmount;

    private Integer type;

    private String reason;

    private String description;

    private String proofPics;

    private Integer status;

    private LocalDateTime createTime;

    private String handleMan;

    private LocalDateTime handleTime;

    private String handleRemark;
}
