package com.ecommerce.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("用户统计VO")
public class UserStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("总用户数")
    private Long totalUsers;

    @ApiModelProperty("今日新增")
    private Long todayNewUsers;

    @ApiModelProperty("本周新增")
    private Long weekNewUsers;

    @ApiModelProperty("本月新增")
    private Long monthNewUsers;

    @ApiModelProperty("活跃用户数")
    private Long activeUsers;

    @ApiModelProperty("禁用用户数")
    private Long disabledUsers;

    @ApiModelProperty("男用户数")
    private Long maleUsers;

    @ApiModelProperty("女用户数")
    private Long femaleUsers;
}