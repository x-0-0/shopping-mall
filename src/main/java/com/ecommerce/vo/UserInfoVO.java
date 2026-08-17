package com.ecommerce.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class UserInfoVO {

    private Long id;

    private String username;

    private String phone;

    private String email;

    private String nickname;

    private String avatar;

    private Integer gender;

    private LocalDate birthday;

    private Long memberLevelId;

    private String memberLevelName;

    private Integer points;

    private Integer growth;

    private Integer status;

    private String city;

    private String job;

    private String signature;

    private String role;

    private LocalDateTime createTime;
}
