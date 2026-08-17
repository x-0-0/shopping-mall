package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oms_order_return")
public class OmsOrderReturn extends BaseEntity {

    private static final long serialVersionUID = 1L;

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

    private Long userId;

    private String handleMan;

    private LocalDateTime handleTime;

    private String handleRemark;

    private String receiveMan;

    private LocalDateTime receiveTime;

    private String receiveRemark;
}
