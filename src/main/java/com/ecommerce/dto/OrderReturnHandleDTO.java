package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class OrderReturnHandleDTO {

    @NotNull(message = "售后ID不能为空")
    private Long id;

    private String handleRemark;
}
