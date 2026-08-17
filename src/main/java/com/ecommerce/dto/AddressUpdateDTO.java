package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AddressUpdateDTO {

    @NotNull(message = "地址ID不能为空")
    private Long id;

    private String name;

    private String phone;

    private String province;

    private String city;

    private String district;

    private String detail;

    private Boolean isDefault;
}
