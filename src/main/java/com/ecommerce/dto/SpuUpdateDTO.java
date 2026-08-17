package com.ecommerce.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel("更新SPU DTO")
public class SpuUpdateDTO {

    @NotNull(message = "商品ID不能为空")
    @ApiModelProperty(value = "商品ID", required = true)
    private Long id;

    @NotBlank(message = "商品名称不能为空")
    @ApiModelProperty(value = "商品名称", required = true)
    private String name;

    @ApiModelProperty("副标题")
    private String subtitle;

    @NotNull(message = "分类ID不能为空")
    @ApiModelProperty(value = "分类ID", required = true)
    private Long categoryId;

    @ApiModelProperty("主图")
    private String mainImage;

    @ApiModelProperty("副图列表")
    private String subImages;

    @ApiModelProperty("商品详情")
    private String detail;

    @ApiModelProperty("价格")
    private BigDecimal price;

    @ApiModelProperty("原价")
    private BigDecimal originalPrice;

    @ApiModelProperty("库存")
    private Integer stock;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("品牌")
    private String brand;

    @ApiModelProperty("状态")
    private Integer status;

    @Valid
    @ApiModelProperty("SKU列表")
    private List<SkuUpdateDTO> skuList;

    @Valid
    @ApiModelProperty("规格列表")
    private List<SpecUpdateDTO> specList;

    @Data
    @ApiModel("更新SKU DTO")
    public static class SkuUpdateDTO {

        @ApiModelProperty("SKU ID")
        private Long id;

        @ApiModelProperty("SKU编码")
        private String skuCode;

        @ApiModelProperty("SKU名称")
        private String name;

        @ApiModelProperty("规格值JSON")
        private String specValues;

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

    @Data
    @ApiModel("更新规格DTO")
    public static class SpecUpdateDTO {

        @ApiModelProperty("规格ID")
        private Long id;

        @ApiModelProperty("规格名称")
        private String specName;

        @ApiModelProperty("规格值")
        private String specValues;

        @ApiModelProperty("排序")
        private Integer sort;
    }
}
