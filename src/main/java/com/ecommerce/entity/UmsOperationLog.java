package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ums_operation_log")
public class UmsOperationLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long adminId;

    private String username;

    private String title;

    private Integer businessType;

    private String method;

    private String requestMethod;

    private String requestUrl;

    private String requestParams;

    private String responseResult;

    private String ip;

    private Integer status;

    private String errorMsg;

    private Long costTime;
}
