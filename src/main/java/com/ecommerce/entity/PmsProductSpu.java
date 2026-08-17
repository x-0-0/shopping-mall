package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_product_spu")
public class PmsProductSpu extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String name;

    private Long categoryId;

    private Long brandId;

    private String description;

    private String mainImage;

    private String images;

    private Integer saleCount;

    private Integer viewCount;

    private Integer status;

private Integer sort;

private String subImages;
}