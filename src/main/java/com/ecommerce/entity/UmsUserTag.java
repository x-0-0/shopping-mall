package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ums_user_tag")
public class UmsUserTag extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String name;

    private Integer type;

    private String color;

    private String description;

    private Integer status;
}