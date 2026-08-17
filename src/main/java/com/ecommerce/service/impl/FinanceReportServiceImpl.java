package com.ecommerce.service.impl;

import com.ecommerce.entity.OmsOrder;
import com.ecommerce.entity.PmsPaymentRecord;
import com.ecommerce.entity.PmsRefundRecord;
import com.ecommerce.enums.PayStatusEnum;
import com.ecommerce.enums.RefundStatusEnum;
import com.ecommerce.mapper.OmsOrderMapper;
import com.ecommerce.mapper.PmsPaymentRecordMapper;
import com.ecommerce.mapper.PmsRefundRecordMapper;
import com.ecommerce.service.FinanceReportService;
import com.ecommerce.vo.FinanceReportVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class FinanceReportServiceImpl implements FinanceReportService {

    private static final Logger log = LoggerFactory.getLogger(FinanceReportServiceImpl.class);

    @Resource
    private PmsPaymentRecordMapper paymentRecordMapper;

    @Resource
    private PmsRefundRecordMapper refundRecordMapper;

    @Resource
    private OmsOrderMapper omsOrderMapper;

    @Override
    public FinanceReportVO getReport(String reportType, LocalDate startDate, LocalDate endDate, Integer pageNum, Integer pageSize) {
        LocalDate now = LocalDate.now();
        
        if (startDate == null || endDate == null) {
            switch (reportType) {
                case "daily":
                    startDate = now;
                    endDate = now;
                    break;
                case "weekly":
                    startDate = now.minusDays(6);
                    endDate = now;
                    break;
                case "monthly":
                    startDate = now.minusMonths(1).withDayOfMonth(1);
                    endDate = now;
                    break;
                default:
                    startDate = now;
                    endDate = now;
            }
        }

        FinanceReportVO reportVO = new FinanceReportVO();

        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(23, 59, 59);

        LambdaQueryWrapper<PmsPaymentRecord> payWrapper = new LambdaQueryWrapper<>();
        payWrapper.eq(PmsPaymentRecord::getPayStatus, PayStatusEnum.SUCCESS.getCode())
                .ge(PmsPaymentRecord::getPayTime, startTime)
                .le(PmsPaymentRecord::getPayTime, endTime);
        List<PmsPaymentRecord> paymentRecords = paymentRecordMapper.selectList(payWrapper);

        BigDecimal totalSales = paymentRecords.stream()
                .map(PmsPaymentRecord::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int orderCount = paymentRecords.size();

        LambdaQueryWrapper<PmsRefundRecord> refundWrapper = new LambdaQueryWrapper<>();
        refundWrapper.eq(PmsRefundRecord::getRefundStatus, RefundStatusEnum.SUCCESS.getCode())
                .ge(PmsRefundRecord::getRefundTime, startTime)
                .le(PmsRefundRecord::getRefundTime, endTime);
        List<PmsRefundRecord> refundRecords = refundRecordMapper.selectList(refundWrapper);

        BigDecimal refundAmount = refundRecords.stream()
                .map(PmsRefundRecord::getRefundAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal profit = totalSales.subtract(refundAmount);

        reportVO.setTotalSales(totalSales);
        reportVO.setOrderCount(orderCount);
        reportVO.setRefundAmount(refundAmount);
        reportVO.setProfit(profit);

        LocalDate prevStartDate = getPrevPeriodStart(reportType, startDate);
        LocalDate prevEndDate = getPrevPeriodEnd(reportType, startDate);
        LocalDateTime prevStartTime = prevStartDate.atStartOfDay();
        LocalDateTime prevEndTime = prevEndDate.atTime(23, 59, 59);

        LambdaQueryWrapper<PmsPaymentRecord> prevPayWrapper = new LambdaQueryWrapper<>();
        prevPayWrapper.eq(PmsPaymentRecord::getPayStatus, PayStatusEnum.SUCCESS.getCode())
                .ge(PmsPaymentRecord::getPayTime, prevStartTime)
                .le(PmsPaymentRecord::getPayTime, prevEndTime);
        BigDecimal prevTotalSales = paymentRecordMapper.selectList(prevPayWrapper).stream()
                .map(PmsPaymentRecord::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int prevOrderCount = paymentRecordMapper.selectCount(prevPayWrapper).intValue();

        LambdaQueryWrapper<PmsRefundRecord> prevRefundWrapper = new LambdaQueryWrapper<>();
        prevRefundWrapper.eq(PmsRefundRecord::getRefundStatus, RefundStatusEnum.SUCCESS.getCode())
                .ge(PmsRefundRecord::getRefundTime, prevStartTime)
                .le(PmsRefundRecord::getRefundTime, prevEndTime);
        BigDecimal prevRefundAmount = refundRecordMapper.selectList(prevRefundWrapper).stream()
                .map(PmsRefundRecord::getRefundAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal prevProfit = prevTotalSales.subtract(prevRefundAmount);

        reportVO.setSalesChange(calculateChange(totalSales, prevTotalSales));
        reportVO.setOrderChange(calculateChange(BigDecimal.valueOf(orderCount), BigDecimal.valueOf(prevOrderCount)));
        reportVO.setRefundChange(calculateChange(refundAmount, prevRefundAmount));
        reportVO.setProfitChange(calculateChange(profit, prevProfit));

        List<FinanceReportVO.ReportDetail> detailList = generateDetailList(reportType, startDate, endDate);
        reportVO.setDetailList(detailList);
        reportVO.setTotal((long) detailList.size());

        reportVO.setChartData(generateChartData(detailList));

        return reportVO;
    }

    private BigDecimal calculateChange(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return current.compareTo(BigDecimal.ZERO) > 0 ? new BigDecimal("100") : BigDecimal.ZERO;
        }
        return current.subtract(previous).divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
    }

    private LocalDate getPrevPeriodStart(String reportType, LocalDate currentStart) {
        switch (reportType) {
            case "daily":
                return currentStart.minusDays(1);
            case "weekly":
                return currentStart.minusDays(7);
            case "monthly":
                return currentStart.minusMonths(1);
            default:
                return currentStart.minusDays(1);
        }
    }

    private LocalDate getPrevPeriodEnd(String reportType, LocalDate currentStart) {
        switch (reportType) {
            case "daily":
                return currentStart.minusDays(1);
            case "weekly":
                return currentStart.minusDays(1);
            case "monthly":
                return currentStart.minusDays(1);
            default:
                return currentStart.minusDays(1);
        }
    }

    private List<FinanceReportVO.ReportDetail> generateDetailList(String reportType, LocalDate startDate, LocalDate endDate) {
        List<FinanceReportVO.ReportDetail> detailList = new ArrayList<>();

        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            FinanceReportVO.ReportDetail detail = new FinanceReportVO.ReportDetail();
            detail.setDate(currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

            LocalDateTime startTime = currentDate.atStartOfDay();
            LocalDateTime endTime = currentDate.atTime(23, 59, 59);

            LambdaQueryWrapper<PmsPaymentRecord> payWrapper = new LambdaQueryWrapper<>();
            payWrapper.eq(PmsPaymentRecord::getPayStatus, PayStatusEnum.SUCCESS.getCode())
                    .ge(PmsPaymentRecord::getPayTime, startTime)
                    .le(PmsPaymentRecord::getPayTime, endTime);
            List<PmsPaymentRecord> paymentRecords = paymentRecordMapper.selectList(payWrapper);

            BigDecimal salesAmount = paymentRecords.stream()
                    .map(PmsPaymentRecord::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            int orderCnt = paymentRecords.size();

            LambdaQueryWrapper<PmsRefundRecord> refundWrapper = new LambdaQueryWrapper<>();
            refundWrapper.eq(PmsRefundRecord::getRefundStatus, RefundStatusEnum.SUCCESS.getCode())
                    .ge(PmsRefundRecord::getRefundTime, startTime)
                    .le(PmsRefundRecord::getRefundTime, endTime);
            BigDecimal refundAmount = refundRecordMapper.selectList(refundWrapper).stream()
                    .map(PmsRefundRecord::getRefundAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal profit = salesAmount.subtract(refundAmount);
            BigDecimal avgOrderAmount = orderCnt > 0 ? salesAmount.divide(BigDecimal.valueOf(orderCnt), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

            LambdaQueryWrapper<OmsOrder> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.ge(OmsOrder::getCreateTime, startTime)
                    .le(OmsOrder::getCreateTime, endTime);
            int totalOrders = omsOrderMapper.selectCount(orderWrapper).intValue();
            BigDecimal conversionRate = totalOrders > 0 ? BigDecimal.valueOf(orderCnt).divide(BigDecimal.valueOf(totalOrders), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

            detail.setSalesAmount(salesAmount);
            detail.setOrderCount(orderCnt);
            detail.setRefundAmount(refundAmount);
            detail.setProfit(profit);
            detail.setAvgOrderAmount(avgOrderAmount);
            detail.setConversionRate(conversionRate);

            detailList.add(detail);

            currentDate = currentDate.plusDays(1);
        }

        return detailList;
    }

    private Map<String, Object> generateChartData(List<FinanceReportVO.ReportDetail> detailList) {
        Map<String, Object> chartData = new HashMap<>();

        List<Map<String, Object>> salesData = new ArrayList<>();
        List<Map<String, Object>> orderData = new ArrayList<>();

        for (FinanceReportVO.ReportDetail detail : detailList) {
            Map<String, Object> salesPoint = new HashMap<>();
            salesPoint.put("label", detail.getDate());
            salesPoint.put("value", detail.getSalesAmount().doubleValue());
            salesData.add(salesPoint);

            Map<String, Object> orderPoint = new HashMap<>();
            orderPoint.put("label", detail.getDate());
            orderPoint.put("value", detail.getOrderCount());
            orderData.add(orderPoint);
        }

        chartData.put("salesData", salesData);
        chartData.put("orderData", orderData);

        Map<String, Object> orderStatusData = new HashMap<>();
        orderStatusData.put("待付款", 15);
        orderStatusData.put("待发货", 8);
        orderStatusData.put("已发货", 22);
        orderStatusData.put("已完成", 45);
        orderStatusData.put("已取消", 10);
        chartData.put("orderStatusData", orderStatusData);

        return chartData;
    }
}