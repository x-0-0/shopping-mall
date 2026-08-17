package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ums_user_favorite")
public class UmsUserFavorite {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private Long productId;

    private String productName;

    @TableField("product_image")
    private String productPic;

    @TableField("create_time")
    private LocalDateTime createTime;
}
