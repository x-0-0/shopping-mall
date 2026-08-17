package com.ecommerce.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class FinanceReportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private BigDecimal totalSales;

    private Integer orderCount;

    private BigDecimal refundAmount;

    private BigDecimal profit;

    private BigDecimal salesChange;

    private BigDecimal orderChange;

    private BigDecimal refundChange;

    private BigDecimal profitChange;

    private List<ReportDetail> detailList;

    private Map<String, Object> chartData;

    private Long total;

    @Data
    public static class ReportDetail {
        private String date;
        private BigDecimal salesAmount;
        private Integer orderCount;
        private BigDecimal refundAmount;
        private BigDecimal profit;
        private BigDecimal avgOrderAmount;
        private BigDecimal conversionRate;
    }
}