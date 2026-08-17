package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_dict")
public class PmsDict extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String type;

    private String name;

    private String code;

    private String value;

    private Integer sortOrder;

    private Integer status;

    private String description;
}