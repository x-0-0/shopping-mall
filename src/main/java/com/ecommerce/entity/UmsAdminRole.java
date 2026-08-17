package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ums_admin_role")
public class UmsAdminRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long adminId;

    private Long roleId;
}
