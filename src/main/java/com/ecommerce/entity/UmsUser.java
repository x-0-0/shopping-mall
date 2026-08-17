package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ums_user")
public class UmsUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String username;

    private String password;

    private String salt;

    private String phone;

    private String email;

    private String avatar;

    private String nickname;

    private Integer gender;

    private LocalDate birthday;

    private Long memberLevelId;

    private Integer points;

    private Integer growth;

    private Integer status;

    private String city;

    private String job;

    private String signature;
}
