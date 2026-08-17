package com.ecommerce.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AddressVO {

    private Long id;

    private Long userId;

    private String name;

    private String phone;

    private Integer postCode;

    private String province;

    private String city;

    private String district;

    private String detail;

    @JsonProperty("default")
    private Boolean isDefault;

    private LocalDateTime createTime;
}