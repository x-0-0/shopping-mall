package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.CouponAddDTO;
import com.ecommerce.dto.CouponQueryDTO;
import com.ecommerce.dto.CouponUpdateDTO;
import com.ecommerce.service.SmsCouponService;
import com.ecommerce.vo.CouponStatsVO;
import com.ecommerce.vo.CouponVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@Api(tags = "管理端-优惠券管理")
@RestController
@RequestMapping("/admin/coupon")
public class AdminCouponController {

    @Resource
    private SmsCouponService couponService;

    @ApiOperation("优惠券分页列表")
    @GetMapping("/list")
    public Result<PageResult<CouponVO>> listPage(CouponQueryDTO dto) {
        return Result.ok(couponService.listPage(dto));
    }

    @ApiOperation("优惠券详情")
    @GetMapping("/{id}")
    public Result<CouponVO> getDetail(@PathVariable Long id) {
        return Result.ok(couponService.getDetail(id));
    }

    @ApiOperation("添加优惠券")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody CouponAddDTO dto) {
        couponService.add(dto);
        return Result.ok();
    }

    @ApiOperation("更新优惠券")
    @PutMapping
    public Result<Void> update(@RequestBody CouponUpdateDTO dto) {
        couponService.update(dto);
        return Result.ok();
    }

    @ApiOperation("删除优惠券")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        couponService.delete(id);
        return Result.ok();
    }

    @ApiOperation("发布优惠券")
    @PostMapping("/publish/{id}")
    public Result<Void> publish(@PathVariable Long id) {
        couponService.publish(id);
        return Result.ok();
    }

    @ApiOperation("优惠券统计")
    @GetMapping("/{id}/stats")
    public Result<CouponStatsVO> getStats(@PathVariable Long id) {
        return Result.ok(couponService.getStats(id));
    }
}
