package com.ecommerce.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.PmsProductSku;
import com.ecommerce.mapper.PmsProductSkuMapper;
import com.ecommerce.service.PmsProductSkuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "管理端-库存管理")
@RestController
@RequestMapping("/admin/stock")
public class AdminStockController {

    @Autowired
    private PmsProductSkuMapper skuMapper;

    @Autowired
    private PmsProductSkuService skuService;

    @ApiOperation("获取库存列表")
    @GetMapping("/list")
    public Result<PageResult<PmsProductSku>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer stockStatus,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LambdaQueryWrapper<PmsProductSku> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(PmsProductSku::getSkuName, keyword);
        }
        if (stockStatus != null) {
            if (stockStatus == 0) {
                wrapper.eq(PmsProductSku::getStock, 0);
            } else if (stockStatus == 1) {
                wrapper.lt(PmsProductSku::getStock, 10).gt(PmsProductSku::getStock, 0);
            } else if (stockStatus == 2) {
                wrapper.ge(PmsProductSku::getStock, 10);
            }
        }
        wrapper.orderByDesc(PmsProductSku::getCreateTime);
        
        IPage<PmsProductSku> page = new Page<>(pageNum, pageSize);
        IPage<PmsProductSku> resultPage = skuMapper.selectPage(page, wrapper);
        
        return Result.ok(PageResult.of(resultPage.getRecords(), resultPage.getTotal(), pageNum, pageSize));
    }

    @ApiOperation("调整库存")
    @PutMapping("/adjust")
    public Result<Void> adjustStock(@RequestBody Map<String, Object> params) {
        Long skuId = Long.parseLong(params.get("skuId").toString());
        Integer quantity = Integer.parseInt(params.get("quantity").toString());
        skuService.updateStock(skuId, quantity);
        return Result.ok();
    }

    @ApiOperation("批量调整库存")
    @PutMapping("/batchAdjust")
    public Result<Void> batchAdjustStock(@RequestBody List<Map<String, Object>> items) {
        for (Map<String, Object> item : items) {
            Long skuId = Long.parseLong(item.get("skuId").toString());
            Integer quantity = Integer.parseInt(item.get("quantity").toString());
            skuService.updateStock(skuId, quantity);
        }
        return Result.ok();
    }

    @ApiOperation("获取库存统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        List<PmsProductSku> list = skuMapper.selectList(new LambdaQueryWrapper<>());
        int totalStock = 0;
        int warningCount = 0;
        int outOfStockCount = 0;
        
        for (PmsProductSku sku : list) {
            totalStock += sku.getStock() != null ? sku.getStock() : 0;
            if (sku.getStock() != null && sku.getStock() < 10) {
                warningCount++;
            }
            if (sku.getStock() != null && sku.getStock() == 0) {
                outOfStockCount++;
            }
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStock", totalStock);
        stats.put("normalCount", list.size() - warningCount);
        stats.put("warningCount", warningCount);
        stats.put("outOfStockCount", outOfStockCount);
        
        return Result.ok(stats);
    }

    @ApiOperation("获取SKU详情")
    @GetMapping("/{skuId}")
    public Result<PmsProductSku> getById(@PathVariable Long skuId) {
        PmsProductSku sku = skuMapper.selectById(skuId);
        if (sku == null) {
            return Result.error("SKU不存在");
        }
        return Result.ok(sku);
    }
}