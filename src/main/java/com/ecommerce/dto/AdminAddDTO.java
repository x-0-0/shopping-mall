package com.ecommerce.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class AdminAddDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;

    private String password;

    private String nickname;

    private String avatar;

    private String email;

    private String phone;

    private Integer status;
}
