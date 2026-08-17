package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ums_member_level")
public class UmsMemberLevel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String name;

    private Integer growthPoint;

    private BigDecimal discount;

    private BigDecimal freeShippingPoint;

    private String privilege;
}
