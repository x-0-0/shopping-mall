package com.ecommerce.service;

import com.ecommerce.vo.FinanceReportVO;

import java.time.LocalDate;

public interface FinanceReportService {

    FinanceReportVO getReport(String reportType, LocalDate startDate, LocalDate endDate, Integer pageNum, Integer pageSize);
}