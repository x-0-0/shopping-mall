package com.ecommerce.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class AdminLoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String token;

    private AdminInfoVO adminInfo;
}
