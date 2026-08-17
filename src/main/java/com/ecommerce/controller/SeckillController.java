package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.context.UserContext;
import com.ecommerce.service.SmsSeckillService;
import com.ecommerce.vo.SeckillActivityVO;
import com.ecommerce.vo.SeckillSkuVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "秒杀接口")
@RestController
@RequestMapping("/seckill")
public class SeckillController {

    @Resource
    private SmsSeckillService seckillService;

    @ApiOperation("当前秒杀活动列表")
    @GetMapping("/activities")
    public Result<List<SeckillActivityVO>> listCurrentActivities() {
        return Result.ok(seckillService.listCurrentActivities());
    }

    @ApiOperation("活动商品列表")
    @GetMapping("/activity/{activityId}/skus")
    public Result<List<SeckillSkuVO>> getSeckillSkus(@PathVariable Long activityId) {
        return Result.ok(seckillService.getSeckillSkus(activityId));
    }

    @ApiOperation("秒杀商品详情")
    @GetMapping("/sku/{seckillSkuId}")
    public Result<SeckillSkuVO> getSeckillSkuDetail(@PathVariable Long seckillSkuId) {
        return Result.ok(seckillService.getSeckillSkuDetail(seckillSkuId));
    }

    @ApiOperation("秒杀下单")
    @PostMapping("/order/{seckillSkuId}")
    public Result<String> seckill(@PathVariable Long seckillSkuId) {
        Long userId = UserContext.getUserId();
        String orderNo = seckillService.seckill(userId, seckillSkuId);
        return Result.ok(orderNo);
    }

    @ApiOperation("获取秒杀结果")
    @GetMapping("/result/{seckillSkuId}")
    public Result<String> getSeckillResult(@PathVariable Long seckillSkuId) {
        return Result.ok(seckillService.getSeckillResult(seckillSkuId));
    }

    @ApiOperation("获取当前所有秒杀商品列表")
    @GetMapping("/skus")
    public Result<List<SeckillSkuVO>> listAllSeckillSkus() {
        return Result.ok(seckillService.listAllCurrentSeckillSkus());
    }
}
