package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oms_logistics_company")
public class OmsLogisticsCompany extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String name;

    private String code;

    private String logo;

    private String apiUrl;

    private Integer sort;

    private Integer status;
}