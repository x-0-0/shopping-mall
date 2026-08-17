package com.ecommerce.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("订单统计VO")
public class OrderStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("待付款数量")
    private Integer pendingPayment;

    @ApiModelProperty("待发货数量")
    private Integer pendingDelivery;

    @ApiModelProperty("已发货数量")
    private Integer shipped;

    @ApiModelProperty("已完成数量")
    private Integer completed;

    @ApiModelProperty("已取消数量")
    private Integer cancelled;

    @ApiModelProperty("总订单数")
    private Integer total;
}