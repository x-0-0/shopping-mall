package com.ecommerce.common;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String orderBy;

    private String orderDirection = "asc";

    private String operator;

    private String module;

    private String operationType;

    private LocalDate startTime;

    private LocalDate endTime;
}
