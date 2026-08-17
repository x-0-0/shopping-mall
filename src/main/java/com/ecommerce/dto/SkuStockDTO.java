package com.ecommerce.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("SKU库存DTO")
public class SkuStockDTO {

    @NotNull(message = "SKU ID不能为空")
    @ApiModelProperty(value = "SKU ID", required = true)
    private Long skuId;

    @NotNull(message = "库存数量不能为空")
    @ApiModelProperty(value = "库存数量", required = true)
    private Integer quantity;
}
