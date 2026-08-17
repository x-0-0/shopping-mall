package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ums_points_history")
public class UmsPointsHistory {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("user_name")
    private String userName;

    @TableField("points")
    private Integer points;

    @TableField("type")
    private Integer type;

    @TableField("reason")
    private String reason;

    @TableField("balance")
    private Integer balance;

    @TableField("create_time")
    private LocalDateTime createTime;
}