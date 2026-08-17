package com.ecommerce.controller;

import com.ecommerce.annotation.RateLimit;
import com.ecommerce.annotation.RateLimit.RateType;
import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.context.UserContext;
import com.ecommerce.service.SmsCouponService;
import com.ecommerce.vo.CouponVO;
import com.ecommerce.vo.UserCouponVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Api(tags = "优惠券接口")
@RestController
@RequestMapping("/coupon")
public class CouponController {

    @Resource
    private SmsCouponService couponService;

    @ApiOperation("可领取优惠券列表")
    @GetMapping("/list")
    public Result<PageResult<CouponVO>> listAvailable(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(couponService.listAvailable(pageNum, pageSize));
    }

    @ApiOperation("优惠券详情")
    @GetMapping("/{id}")
    public Result<CouponVO> getDetail(@PathVariable Long id) {
        return Result.ok(couponService.getDetail(id));
    }

    @RateLimit(key = "coupon:receive", limit = 10, windowSeconds = 3600, rateType = RateType.USER, message = "领取优惠券过于频繁，请稍后再试")
    @ApiOperation("领取优惠券")
    @PostMapping("/receive/{couponId}")
    public Result<Void> receiveCoupon(@PathVariable Long couponId) {
        couponService.receiveCoupon(couponId);
        return Result.ok();
    }

    @ApiOperation("我的优惠券")
    @GetMapping("/my")
    public Result<List<UserCouponVO>> listMyCoupons(
            @RequestParam(required = false) Integer status) {
        return Result.ok(couponService.listMyCoupons(status));
    }

    @ApiOperation("获取可用优惠券（下单时）")
    @GetMapping("/available")
    public Result<List<UserCouponVO>> getAvailableCoupons(
            @RequestParam BigDecimal amount) {
        Long userId = UserContext.getUserId();
        return Result.ok(couponService.getAvailableCoupons(userId, amount));
    }
}
