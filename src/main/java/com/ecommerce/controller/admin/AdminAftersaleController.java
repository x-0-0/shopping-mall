package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.OmsAftersale;
import com.ecommerce.service.OmsAftersaleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Api(tags = "管理端-售后管理")
@RestController
@RequestMapping("/admin/aftersale")
public class AdminAftersaleController {

    @Resource
    private OmsAftersaleService aftersaleService;

    @ApiOperation("售后列表")
    @GetMapping("/list")
    public Result<PageResult<OmsAftersale>> listPage(@RequestParam Map<String, Object> params) {
        PageResult<OmsAftersale> page = aftersaleService.listPage(params);
        return Result.ok(page);
    }

    @ApiOperation("售后详情")
    @GetMapping("/{id}")
    public Result<OmsAftersale> getDetail(@PathVariable Long id) {
        OmsAftersale detail = aftersaleService.getDetail(id);
        return Result.ok(detail);
    }

    @ApiOperation("审核售后")
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer status = (Integer) params.get("status");
        String remark = (String) params.get("remark");
        aftersaleService.audit(id, status, remark);
        return Result.ok();
    }

    @ApiOperation("确认退款")
    @PutMapping("/{id}/refund")
    public Result<Void> confirmRefund(@PathVariable Long id) {
        aftersaleService.confirmRefund(id);
        return Result.ok();
    }

    @ApiOperation("处理售后")
    @PutMapping("/{id}/handle")
    public Result<Void> handleAftersale(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        aftersaleService.handleAftersale(id, data);
        return Result.ok();
    }
}