package com.ecommerce.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("C端商品查询DTO")
public class ProductQueryDTO {

    @ApiModelProperty("关键词")
    private String keyword;

    @ApiModelProperty("分类ID")
    private Long categoryId;

    @ApiModelProperty("排序字段：price-价格，sale-销量，new-新品")
    private String sortField;

    @ApiModelProperty("排序方式：asc-升序，desc-降序")
    private String sortOrder;

    @ApiModelProperty("最低价格")
    private java.math.BigDecimal minPrice;

    @ApiModelProperty("最高价格")
    private java.math.BigDecimal maxPrice;

    @ApiModelProperty("品牌")
    private String brand;
}
