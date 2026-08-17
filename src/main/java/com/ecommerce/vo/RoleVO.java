package com.ecommerce.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class RoleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String code;

    private String description;

    private Integer status;

    private Integer sort;

    private Integer dataScope;

    private Integer menuCount;

    private LocalDateTime createTime;
}
