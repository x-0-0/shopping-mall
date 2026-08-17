package com.ecommerce.controller;

import com.ecommerce.annotation.RateLimit;
import com.ecommerce.annotation.RateLimit.RateType;
import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.*;
import com.ecommerce.service.OmsOrderReturnService;
import com.ecommerce.service.OmsOrderService;
import com.ecommerce.vo.*;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Resource
    private OmsOrderService orderService;

    @Resource
    private OmsOrderReturnService orderReturnService;

    @GetMapping("/token")
    public Result<String> generateOrderToken() {
        String token = orderService.generateOrderToken();
        return Result.ok(token);
    }

    @PostMapping("/confirm")
    public Result<OrderConfirmVO> confirmOrder(@Valid @RequestBody OrderCreateDTO dto) {
        OrderConfirmVO vo = orderService.confirmOrder(dto);
        return Result.ok(vo);
    }

    @RateLimit(key = "order:create", limit = 5, windowSeconds = 60, rateType = RateType.USER, message = "下单过于频繁，请稍后再试")
    @PostMapping
    public Result<OrderCreateResultVO> createOrder(@Valid @RequestBody OrderCreateDTO dto) {
        OrderCreateResultVO result = orderService.createOrder(dto);
        return Result.ok(result);
    }

    @GetMapping("/list")
    public Result<PageResult<OrderListVO>> listUserOrders(OrderQueryDTO dto) {
        PageResult<OrderListVO> page = orderService.listUserOrders(dto);
        return Result.ok(page);
    }

    @GetMapping("/{id}")
    public Result<OrderDetailVO> getOrderDetail(@PathVariable Long id) {
        OrderDetailVO detail = orderService.getOrderDetail(id);
        return Result.ok(detail);
    }

    @PostMapping("/cancel")
    public Result<Void> cancelOrder(@Valid @RequestBody OrderCancelDTO dto) {
        orderService.cancelOrder(dto.getOrderId(), dto.getReason());
        return Result.ok();
    }

    @PostMapping("/{id}/receive")
    public Result<Void> confirmReceive(@PathVariable Long id) {
        orderService.confirmReceive(id);
        return Result.ok();
    }

    @PostMapping("/paySuccess")
    public Result<Void> paySuccess(@RequestParam String orderNo) {
        orderService.paySuccess(orderNo);
        return Result.ok();
    }

    @PostMapping("/return/apply")
    public Result<Void> applyReturn(@Valid @RequestBody OrderReturnApplyDTO dto) {
        orderReturnService.applyReturn(dto);
        return Result.ok();
    }

    @GetMapping("/return/list")
    public Result<PageResult<OrderReturnVO>> listUserReturns(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<OrderReturnVO> page = orderReturnService.listUserReturns(pageNum, pageSize);
        return Result.ok(page);
    }

    @GetMapping("/return/{id}")
    public Result<OrderReturnVO> getReturnDetail(@PathVariable Long id) {
        OrderReturnVO detail = orderReturnService.getReturnDetail(id);
        return Result.ok(detail);
    }

    @PostMapping("/return/{id}/cancel")
    public Result<Void> cancelReturn(@PathVariable Long id) {
        orderReturnService.cancelReturn(id);
        return Result.ok();
    }

    @GetMapping("/stats")
    public Result<OrderStatsVO> getUserOrderStats() {
        OrderStatsVO stats = orderService.getUserOrderStats();
        return Result.ok(stats);
    }
}
