package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ums_menu")
public class UmsMenu extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long parentId;

    private String name;

    private String path;

    private String component;

    private String perms;

    private Integer type;

    private String icon;

    private Integer sort;

    private Integer status;

    private Integer visible;
}
