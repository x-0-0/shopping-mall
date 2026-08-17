package com.ecommerce.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel("C端商品详情VO")
public class ProductDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("商品ID")
    private Long id;

    @ApiModelProperty("商品名称")
    private String name;

    @ApiModelProperty("副标题")
    private String subtitle;

    @ApiModelProperty("分类ID")
    private Long categoryId;

    @ApiModelProperty("分类名称")
    private String categoryName;

    @ApiModelProperty("分类路径")
    private List<String> categoryPath;

    @ApiModelProperty("主图")
    private String mainImage;

    @ApiModelProperty("副图列表")
    private List<String> subImageList;

    @ApiModelProperty("商品详情")
    private String detail;

    @ApiModelProperty("价格")
    private BigDecimal price;

    @ApiModelProperty("原价")
    private BigDecimal originalPrice;

    @ApiModelProperty("最低价格")
    private BigDecimal minPrice;

    @ApiModelProperty("最高价格")
    private BigDecimal maxPrice;

    @ApiModelProperty("库存")
    private Integer stock;

    @ApiModelProperty("总库存")
    private Integer totalStock;

    @ApiModelProperty("销量")
    private Integer saleCount;

    @ApiModelProperty("浏览量")
    private Integer viewCount;

    @ApiModelProperty("品牌")
    private String brand;

    @ApiModelProperty("SKU列表")
    private List<SkuVO> skuList;

    @ApiModelProperty("规格列表")
    private List<ProductSpecVO> specList;
}
