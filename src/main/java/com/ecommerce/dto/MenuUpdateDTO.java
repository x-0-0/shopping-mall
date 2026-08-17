package com.ecommerce.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class MenuUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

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
