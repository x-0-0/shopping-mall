package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_system_config")
public class PmsSystemConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String configKey;

    private String configValue;

    private String description;

    private Integer status;
}