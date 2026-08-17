package com.ecommerce.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.common.Result;
import com.ecommerce.dto.ReconciliationQueryDTO;
import com.ecommerce.service.PaymentService;
import com.ecommerce.service.RefundService;
import com.ecommerce.vo.PaymentRecordVO;
import com.ecommerce.vo.ReconciliationVO;
import com.ecommerce.vo.RefundRecordVO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/payment")
public class AdminPaymentController {

    @Resource
    private PaymentService paymentService;

    @Resource
    private RefundService refundService;

    @GetMapping("/records")
    public Result<IPage<PaymentRecordVO>> listPaymentRecords(
            ReconciliationQueryDTO dto,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<PaymentRecordVO> page = paymentService.listPaymentRecords(dto, pageNum, pageSize);
        return Result.ok(page);
    }

    @GetMapping("/refunds")
    public Result<IPage<RefundRecordVO>> listRefundRecords(
            ReconciliationQueryDTO dto,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<RefundRecordVO> page = refundService.listRefundRecords(dto, pageNum, pageSize);
        return Result.ok(page);
    }

    @GetMapping("/reconciliation")
    public Result<List<ReconciliationVO>> getReconciliation(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        List<ReconciliationVO> list = paymentService.dailyReconciliation(date);
        return Result.ok(list);
    }

    @PostMapping("/confirm")
    public Result<Void> confirmReconciliation(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        paymentService.confirmReconciliation(date);
        return Result.ok();
    }

    @GetMapping("/refund/{id}")
    public Result<RefundRecordVO> getRefundDetail(@PathVariable Long id) {
        RefundRecordVO detail = refundService.getRefundDetail(id);
        return Result.ok(detail);
    }

    @PostMapping("/refund/{id}/approve")
    public Result<Void> approveRefund(@PathVariable Long id) {
        refundService.approveRefund(id);
        return Result.ok();
    }

    @PostMapping("/refund/{id}/reject")
    public Result<Void> rejectRefund(@PathVariable Long id, @RequestBody Map<String, String> body) {
        refundService.rejectRefund(id, body.get("remark"));
        return Result.ok();
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportPaymentRecords(ReconciliationQueryDTO dto) {
        byte[] data = paymentService.exportPaymentRecords(dto);
        
        String filename = "payment_records_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", encodedFilename);
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFilename + "\"; filename*=UTF-8''" + encodedFilename);
        
        return ResponseEntity.ok().headers(headers).body(data);
    }
}
