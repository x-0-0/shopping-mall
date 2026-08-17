package com.ecommerce.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("用户查询DTO")
public class UserQueryDTO {

    @ApiModelProperty("关键词(用户名/手机号/邮箱)")
    private String keyword;

    @ApiModelProperty("状态(0-禁用 1-启用)")
    private Integer status;

    @ApiModelProperty("会员等级ID")
    private Long memberLevelId;

    @ApiModelProperty("性别(0-未知 1-男 2-女)")
    private Integer gender;

    @ApiModelProperty("最小积分")
    private Integer minPoints;

    @ApiModelProperty("最大积分")
    private Integer maxPoints;
}