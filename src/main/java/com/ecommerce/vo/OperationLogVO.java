package com.ecommerce.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class OperationLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long adminId;

    private String adminUsername;

    private String module;

    private String title;

    private String businessType;

    private String method;

    private String requestMethod;

    private String requestUrl;

    private String requestParam;

    private String responseResult;

    private String ip;

    private Integer status;

    private String errorMsg;

    private Long costTime;

    private LocalDateTime createTime;

    private String operator;

    private String operationType;

    private String operationDesc;

    private Long targetId;

    private String userAgent;

    private String requestParams;
}
