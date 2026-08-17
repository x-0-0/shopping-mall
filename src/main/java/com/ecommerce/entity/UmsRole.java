package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ums_role")
public class UmsRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String name;

    private String code;

    private String description;

    private Integer status;

    private Integer sort;

    private Integer dataScope;
}
