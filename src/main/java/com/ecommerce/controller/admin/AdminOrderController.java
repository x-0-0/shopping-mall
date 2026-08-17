package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.OrderDeliveryDTO;
import com.ecommerce.dto.OrderQueryDTO;
import com.ecommerce.service.OmsOrderService;
import com.ecommerce.vo.OrderDetailVO;
import com.ecommerce.vo.OrderStatsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Api(tags = "管理端-订单管理")
@RestController
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Resource
    private OmsOrderService orderService;

    @ApiOperation("订单列表")
    @GetMapping("/list")
    public Result<PageResult<OrderDetailVO>> listPage(OrderQueryDTO dto) {
        PageResult<OrderDetailVO> page = orderService.listPage(dto);
        return Result.ok(page);
    }

    @ApiOperation("订单详情")
    @GetMapping("/{id}")
    public Result<OrderDetailVO> getDetail(@PathVariable Long id) {
        OrderDetailVO detail = orderService.getDetail(id);
        return Result.ok(detail);
    }

    @ApiOperation("订单统计")
    @GetMapping("/stats")
    public Result<OrderStatsVO> getOrderStats() {
        OrderStatsVO stats = orderService.getOrderStats();
        return Result.ok(stats);
    }

    @ApiOperation("订单发货")
    @PostMapping("/delivery")
    public Result<Void> delivery(@Valid @RequestBody OrderDeliveryDTO dto) {
        orderService.delivery(dto);
        return Result.ok();
    }

    @ApiOperation("批量发货")
    @PostMapping("/batchDelivery")
    public Result<Void> batchDelivery(@RequestBody List<OrderDeliveryDTO> list) {
        orderService.batchDelivery(list);
        return Result.ok();
    }

    @ApiOperation("关闭订单")
    @PostMapping("/{id}/close")
    public Result<Void> closeOrder(@PathVariable Long id) {
        orderService.closeOrder(id);
        return Result.ok();
    }

    @ApiOperation("确认收货")
    @PostMapping("/{id}/confirm")
    public Result<Void> confirmReceive(@PathVariable Long id) {
        orderService.adminConfirmReceive(id);
        return Result.ok();
    }

    @ApiOperation("导出订单")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportOrders(OrderQueryDTO dto) {
        byte[] data = orderService.exportOrders(dto);
        
        String filename = "orders_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", encodedFilename);
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFilename + "\"; filename*=UTF-8''" + encodedFilename);
        
        return ResponseEntity.ok().headers(headers).body(data);
    }
}
