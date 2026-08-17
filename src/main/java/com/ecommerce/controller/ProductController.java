package com.ecommerce.controller;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.entity.PmsProductReview;
import com.ecommerce.service.PmsCategoryService;
import com.ecommerce.service.PmsProductReviewService;
import com.ecommerce.service.PmsProductService;
import com.ecommerce.vo.CategoryTreeVO;
import com.ecommerce.vo.ProductDetailVO;
import com.ecommerce.vo.SkuVO;
import com.ecommerce.vo.SpuListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "C端-商品接口")
@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private PmsProductService productService;

    @Autowired
    private PmsCategoryService categoryService;

    @Autowired
    private PmsProductReviewService reviewService;

    @ApiOperation("商品列表")
    @GetMapping("/list")
    public Result<PageResult<SpuListVO>> list(ProductQueryDTO dto,
                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(productService.listProducts(dto, pageNum, pageSize));
    }

    @ApiOperation("商品详情")
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@PathVariable Long id) {
        productService.incrementViewCount(id);
        return Result.ok(productService.getProductDetail(id));
    }

    @ApiOperation("获取SKU信息")
    @GetMapping("/sku/{skuId}")
    public Result<SkuVO> getSkuInfo(@PathVariable Long skuId) {
        return Result.ok(productService.getSkuInfo(skuId));
    }

    @ApiOperation("分类树")
    @GetMapping("/category/tree")
    public Result<List<CategoryTreeVO>> categoryTree() {
        return Result.ok(categoryService.listTree());
    }

    @ApiOperation("增加浏览量")
    @PostMapping("/view/{id}")
    public Result<Void> incrementViewCount(@PathVariable Long id) {
        productService.incrementViewCount(id);
        return Result.ok();
    }

    @ApiOperation("商品评论列表")
    @GetMapping("/{id}/reviews")
    public Result<List<PmsProductReview>> getReviews(@PathVariable Long id) {
        return Result.ok(reviewService.listBySpuId(id));
    }
}
