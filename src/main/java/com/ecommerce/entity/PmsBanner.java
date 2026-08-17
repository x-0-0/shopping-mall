package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_banner")
public class PmsBanner extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String title;

    private String imageUrl;

    private String position;

    private String linkUrl;

    private Integer sortOrder;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer status;
}