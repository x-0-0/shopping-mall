package com.ecommerce.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("商品规格VO")
public class ProductSpecVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("规格ID")
    private Long id;

    @ApiModelProperty("SPU ID")
    private Long spuId;

    @ApiModelProperty("规格名称")
    private String specName;

    @ApiModelProperty("规格值")
    private String specValues;

    @ApiModelProperty("规格值(兼容前端)")
    private String specValue;

    @ApiModelProperty("排序")
    private Integer sort;

    public String getSpecValue() {
        return specValues;
    }
}
