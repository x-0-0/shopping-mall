package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sms_seckill_sku")
public class SmsSeckillSku extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long activityId;

    @TableField("spu_id")
    private Long spuId;

    private Long skuId;

    private String skuName;

    private String skuPic;

    private BigDecimal seckillPrice;

    private BigDecimal originalPrice;

    @TableField("seckill_stock")
    private Integer stock;

    @TableField("original_stock")
    private Integer originalStock;

    private Integer soldCount;

    private Integer sort;

    private Integer status;
}