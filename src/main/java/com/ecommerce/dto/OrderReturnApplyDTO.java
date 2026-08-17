package com.ecommerce.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderReturnApplyDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "订单项ID不能为空")
    private Long orderItemId;

    @NotNull(message = "售后类型不能为空")
    private Integer type;

    @NotBlank(message = "售后原因不能为空")
    private String reason;

    private String description;

    private List<String> proofPics;

    @NotNull(message = "退款金额不能为空")
    private BigDecimal returnAmount;
}
