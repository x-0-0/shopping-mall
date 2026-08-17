package com.ecommerce.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@ApiModel("用户列表VO")
public class UserListVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("用户ID")
    private Long id;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("昵称")
    private String nickname;

    @ApiModelProperty("性别(0-未知 1-男 2-女)")
    private Integer gender;

    @ApiModelProperty("生日")
    private LocalDate birthday;

    @ApiModelProperty("会员等级ID")
    private Long memberLevelId;

    @ApiModelProperty("会员等级名称")
    private String memberLevelName;

    @ApiModelProperty("积分")
    private Integer points;

    @ApiModelProperty("成长值")
    private Integer growth;

    @ApiModelProperty("状态(0-禁用 1-启用)")
    private Integer status;

    @ApiModelProperty("城市")
    private String city;

    @ApiModelProperty("职业")
    private String job;

    @ApiModelProperty("个性签名")
    private String signature;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;

    @ApiModelProperty("订单数量")
    private Integer orderCount;

    @ApiModelProperty("总消费金额")
    private java.math.BigDecimal totalAmount;
}