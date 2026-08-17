package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.OrderQueryDTO;
import com.ecommerce.dto.OrderReturnHandleDTO;
import com.ecommerce.service.OmsOrderReturnService;
import com.ecommerce.vo.OrderReturnVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/admin/return")
public class AdminReturnController {

    @Resource
    private OmsOrderReturnService orderReturnService;

    @GetMapping("/list")
    public Result<PageResult<OrderReturnVO>> listPage(OrderQueryDTO dto) {
        PageResult<OrderReturnVO> page = orderReturnService.listPage(dto);
        return Result.ok(page);
    }

    @GetMapping("/{id}")
    public Result<OrderReturnVO> getDetail(@PathVariable Long id) {
        OrderReturnVO detail = orderReturnService.getDetail(id);
        return Result.ok(detail);
    }

    @PostMapping("/agree")
    public Result<Void> agreeReturn(@Valid @RequestBody OrderReturnHandleDTO dto) {
        orderReturnService.agreeReturn(dto);
        return Result.ok();
    }

    @PostMapping("/reject")
    public Result<Void> rejectReturn(@Valid @RequestBody OrderReturnHandleDTO dto) {
        orderReturnService.rejectReturn(dto);
        return Result.ok();
    }

    @PostMapping("/{id}/completeRefund")
    public Result<Void> completeRefund(@PathVariable Long id) {
        orderReturnService.completeRefund(id);
        return Result.ok();
    }
}
