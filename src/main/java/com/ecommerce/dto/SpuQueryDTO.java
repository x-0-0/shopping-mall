package com.ecommerce.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("SPU查询DTO")
public class SpuQueryDTO {

    @ApiModelProperty("关键词")
    private String keyword;

    @ApiModelProperty("分类ID")
    private Long categoryId;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("品牌")
    private String brand;
}
