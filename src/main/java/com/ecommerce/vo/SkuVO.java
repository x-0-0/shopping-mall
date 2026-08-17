package com.ecommerce.vo;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel("SKU VO")
public class SkuVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("SKU ID")
    private Long id;

    @ApiModelProperty("SPU ID")
    private Long spuId;

    @ApiModelProperty("SKU编码")
    private String skuCode;

    @ApiModelProperty("SKU名称")
    private String skuName;

    @JSONField(name = "name")
    public String getName() {
        return skuName;
    }

    @ApiModelProperty("规格值")
    private String specValues;

    @JSONField(name = "skuSpec")
    public String getSkuSpec() {
        return specValues;
    }

    @ApiModelProperty("价格")
    private BigDecimal price;

    @ApiModelProperty("原价")
    private BigDecimal originalPrice;

    @ApiModelProperty("库存")
    private Integer stock;

    @ApiModelProperty("图片")
    private String image;

    @ApiModelProperty("状态")
    private Integer status;
}
