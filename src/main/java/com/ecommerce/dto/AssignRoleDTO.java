package com.ecommerce.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AssignRoleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long adminId;

    private List<Long> roleIds;
}
