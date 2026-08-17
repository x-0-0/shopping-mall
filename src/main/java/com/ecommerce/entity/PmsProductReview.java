package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_product_review")
public class PmsProductReview extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long spuId;

    private Long skuId;

    private Long userId;

    private String userName;

    private String userAvatar;

    private Integer score;

    private String content;

    private String images;

    private String reply;

    private Integer status;
}