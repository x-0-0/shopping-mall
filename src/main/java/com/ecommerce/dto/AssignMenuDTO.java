package com.ecommerce.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AssignMenuDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long roleId;

    private List<Long> menuIds;
}
