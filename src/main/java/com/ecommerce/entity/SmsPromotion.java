package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sms_promotion")
public class SmsPromotion extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String name;

    private Integer type;

    @TableField("rule_json")
    private String ruleJson;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer status;

    private Integer sort;
}
