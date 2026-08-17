package com.ecommerce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CouponStatsVO {

    private String name;

    private Integer publishCount;

    private Integer receiveCount;

    private Integer useCount;

    private Long receiveUsers;

    private Long useUsers;

    private BigDecimal useAmount;

    private List<ReceiveTrend> receiveTrend;

    @Data
    public static class ReceiveTrend {
        private String date;
        private Integer count;
    }
}