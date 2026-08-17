package com.ecommerce.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MenuVO implements Serializable {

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

    private LocalDateTime createTime;

    private List<MenuVO> children;
}
