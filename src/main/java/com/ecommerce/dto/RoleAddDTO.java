package com.ecommerce.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class RoleAddDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;

    private String code;

    private String description;

    private Integer status;

    private Integer sort;

    private Integer dataScope;
}
