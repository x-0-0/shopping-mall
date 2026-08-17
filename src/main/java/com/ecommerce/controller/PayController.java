package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.dto.PayCallbackDTO;
import com.ecommerce.dto.PayRequestDTO;
import com.ecommerce.dto.RefundRequestDTO;
import com.ecommerce.enums.PayTypeEnum;
import com.ecommerce.service.PaymentService;
import com.ecommerce.service.RefundService;
import com.ecommerce.vo.PayOrderVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/pay")
public class PayController {

    private static final Logger log = LoggerFactory.getLogger(PayController.class);

    @Resource
    private PaymentService paymentService;

    @Resource
    private RefundService refundService;

    @PostMapping("/create")
    public Result<PayOrderVO> createPayOrder(@Valid @RequestBody PayRequestDTO dto) {
        PayOrderVO payOrderVO = paymentService.createPayOrder(dto);
        return Result.ok(payOrderVO);
    }

    @PostMapping("/callback/wx")
    public String wxPayCallback(@RequestBody PayCallbackDTO dto) {
        log.info("收到微信支付回调，paymentNo: {}", dto.getPaymentNo());
        return paymentService.handlePayCallback(dto, PayTypeEnum.WECHAT.getCode());
    }

    @PostMapping("/callback/ali")
    public String aliPayCallback(@RequestBody PayCallbackDTO dto) {
        log.info("收到支付宝回调，paymentNo: {}", dto.getPaymentNo());
        return paymentService.handlePayCallback(dto, PayTypeEnum.ALIPAY.getCode());
    }

    @GetMapping("/status/{orderId}")
    public Result<Integer> queryPayStatus(@PathVariable Long orderId) {
        Integer status = paymentService.queryPayStatus(orderId);
        return Result.ok(status);
    }

    @PostMapping("/refund")
    public Result<String> applyRefund(@Valid @RequestBody RefundRequestDTO dto) {
        String refundNo = refundService.applyRefund(dto);
        return Result.ok(refundNo);
    }

    @PostMapping("/refund/callback")
    public Result<Void> refundCallback(@RequestParam String refundNo,
                                       @RequestParam boolean success,
                                       @RequestBody(required = false) Map<String, Object> callbackData) {
        refundService.handleRefundCallback(refundNo, success, callbackData);
        return Result.ok();
    }
}
