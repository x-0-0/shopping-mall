package com.ecommerce.dto;

import com.ecommerce.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CouponQueryDTO extends PageQuery {

    private String name;

    private Integer type;

    private Integer status;

    private Integer useType;
}
