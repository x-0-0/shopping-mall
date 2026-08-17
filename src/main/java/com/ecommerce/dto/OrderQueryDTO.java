package com.ecommerce.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderQueryDTO {

    private String orderNo;

    private Integer status;

    private Integer payType;

    private String keyword;

    private String receiverName;

    private String receiverPhone;

    private String startDate;

    private String endDate;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
