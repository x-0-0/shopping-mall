package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.SeckillActivityAddDTO;
import com.ecommerce.dto.SeckillSkuAddDTO;
import com.ecommerce.service.SmsSeckillService;
import com.ecommerce.vo.SeckillActivityVO;
import com.ecommerce.vo.SeckillSkuVO;

import java.util.List;
import java.util.Map;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@Api(tags = "管理端-秒杀管理")
@RestController
@RequestMapping("/admin/seckill")
public class AdminSeckillController {

    @Resource
    private SmsSeckillService seckillService;

    @ApiOperation("活动分页列表")
    @GetMapping("/activities")
    public Result<PageResult<SeckillActivityVO>> listActivities(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        return Result.ok(seckillService.listActivities(pageNum, pageSize, name, status));
    }

    @ApiOperation("添加秒杀活动")
    @PostMapping("/activity")
    public Result<Void> addActivity(@Valid @RequestBody SeckillActivityAddDTO dto) {
        seckillService.addActivity(dto);
        return Result.ok();
    }

    @ApiOperation("更新秒杀活动")
    @PutMapping("/activity")
    public Result<Void> updateActivity(@RequestBody SeckillActivityAddDTO dto) {
        seckillService.updateActivity(dto);
        return Result.ok();
    }

    @ApiOperation("删除秒杀活动")
    @DeleteMapping("/activity/{id}")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        seckillService.deleteActivity(id);
        return Result.ok();
    }

    @ApiOperation("添加秒杀商品")
    @PostMapping("/sku")
    public Result<Void> addSeckillSku(@Valid @RequestBody SeckillSkuAddDTO dto) {
        seckillService.addSeckillSku(dto);
        return Result.ok();
    }

    @ApiOperation("更新秒杀库存")
    @PutMapping("/sku/{seckillSkuId}/stock")
    public Result<Void> updateSeckillStock(
            @PathVariable Long seckillSkuId,
            @RequestParam Integer stock) {
        seckillService.updateSeckillStock(seckillSkuId, stock);
        return Result.ok();
    }

    @ApiOperation("预热秒杀库存")
    @PostMapping("/preheat/stock/{activityId}")
    public Result<Void> preheatSeckillStock(@PathVariable Long activityId) {
        seckillService.preheatSeckillStock(activityId);
        return Result.ok();
    }

    @ApiOperation("预热秒杀商品信息")
    @PostMapping("/preheat/products/{activityId}")
    public Result<Void> preheatSeckillProducts(@PathVariable Long activityId) {
        seckillService.preheatSeckillProducts(activityId);
        return Result.ok();
    }

    @ApiOperation("更新活动状态")
    @PutMapping("/activity/{id}/status")
    public Result<Void> updateActivityStatus(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        seckillService.updateActivityStatus(id, request.get("status"));
        return Result.ok();
    }

    @ApiOperation("活动商品列表")
    @GetMapping("/activity/{activityId}/skus")
    public Result<List<SeckillSkuVO>> getSeckillSkus(@PathVariable Long activityId) {
        return Result.ok(seckillService.getSeckillSkus(activityId));
    }

    @ApiOperation("删除秒杀商品")
    @DeleteMapping("/sku/{id}")
    public Result<Void> deleteSeckillSku(@PathVariable Long id) {
        seckillService.deleteSeckillSku(id);
        return Result.ok();
    }
}
