package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class OrderReturnAuditDTO {

    @NotNull(message = "售后ID不能为空")
    private Long id;

    @NotNull(message = "审核结果不能为空")
    private Integer status;

    private String handleRemark;
}
