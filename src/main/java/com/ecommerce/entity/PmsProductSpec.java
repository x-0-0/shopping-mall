package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_product_spec")
public class PmsProductSpec extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long spuId;

    private String specName;

    private String specValues;

    private Integer sort;
}
