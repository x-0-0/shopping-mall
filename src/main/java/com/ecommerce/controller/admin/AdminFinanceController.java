package com.ecommerce.controller.admin;

import com.ecommerce.common.Result;
import com.ecommerce.service.FinanceReportService;
import com.ecommerce.vo.FinanceReportVO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDate;

@RestController
@RequestMapping("/admin/finance")
public class AdminFinanceController {

    @Resource
    private FinanceReportService financeReportService;

    @GetMapping("/report")
    public Result<FinanceReportVO> getReport(
            @RequestParam(defaultValue = "daily") String reportType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        FinanceReportVO report = financeReportService.getReport(reportType, startDate, endDate, pageNum, pageSize);
        return Result.ok(report);
    }
}