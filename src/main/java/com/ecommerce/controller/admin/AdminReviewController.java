package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.PmsProductReview;
import com.ecommerce.service.PmsProductReviewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "管理端-评价管理")
@RestController
@RequestMapping("/admin/review")
public class AdminReviewController {

    @Autowired
    private PmsProductReviewService reviewService;

    @ApiOperation("分页查询评价列表")
    @GetMapping("/page")
    public Result<PageResult<PmsProductReview>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long spuId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer score) {
        return Result.ok(reviewService.listPage(pageNum, pageSize, spuId, status, score));
    }

    @ApiOperation("获取评价详情")
    @GetMapping("/{id}")
    public Result<PmsProductReview> getById(@PathVariable Long id) {
        PmsProductReview review = reviewService.getById(id);
        if (review == null) {
            return Result.error("评价不存在");
        }
        return Result.ok(review);
    }

    @ApiOperation("审核通过")
    @PutMapping("/audit/{id}")
    public Result<Void> audit(@PathVariable Long id, @RequestParam Integer status) {
        reviewService.audit(id, status);
        return Result.ok();
    }

    @ApiOperation("审核通过（简化版）")
    @PutMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id) {
        reviewService.audit(id, 1);
        return Result.ok();
    }

    @ApiOperation("审核拒绝")
    @PutMapping("/reject/{id}")
    public Result<Void> reject(@PathVariable Long id) {
        reviewService.audit(id, 2);
        return Result.ok();
    }

    @ApiOperation("批量审核通过")
    @PutMapping("/batchApprove")
    public Result<Void> batchApprove(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            reviewService.audit(id, 1);
        }
        return Result.ok();
    }

    @ApiOperation("批量审核拒绝")
    @PutMapping("/batchReject")
    public Result<Void> batchReject(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            reviewService.audit(id, 2);
        }
        return Result.ok();
    }

    @ApiOperation("回复评价")
    @PutMapping("/reply/{id}")
    public Result<Void> reply(@PathVariable Long id, @RequestBody Map<String, String> params) {
        reviewService.reply(id, params.get("content"));
        return Result.ok();
    }

    @ApiOperation("删除评价")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return Result.ok();
    }

    @ApiOperation("获取评价统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", reviewService.listPage(1, Integer.MAX_VALUE, null, null, null).getTotal());
        stats.put("pending", reviewService.listPage(1, Integer.MAX_VALUE, null, 0, null).getTotal());
        stats.put("approved", reviewService.listPage(1, Integer.MAX_VALUE, null, 1, null).getTotal());
        stats.put("rejected", reviewService.listPage(1, Integer.MAX_VALUE, null, 2, null).getTotal());
        return Result.ok(stats);
    }
}