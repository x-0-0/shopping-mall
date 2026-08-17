-- ========================================
-- B2C电商数据库脚本
-- Database Version: 1.0
-- Engine: InnoDB
-- Charset: utf8mb4
-- ========================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ========================================
-- 1. 会员等级表
-- ========================================
DROP TABLE IF EXISTS `ums_member_level`;
CREATE TABLE `ums_member_level` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(64) NOT NULL COMMENT '等级名称',
  `growth_point` int NOT NULL DEFAULT 0 COMMENT '成长点',
  `discount` decimal(5,2) NOT NULL DEFAULT 100.00 COMMENT '折扣(%)',
  `free_shipping_point` decimal(10,2) NOT NULL DEFAULT 0 COMMENT '免运费门槛',
  `privilege` varchar(500) DEFAULT NULL COMMENT '特权',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员等级表';

-- ========================================
-- 2. C端用户表
-- ========================================
DROP TABLE IF EXISTS `ums_user`;
CREATE TABLE `ums_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(64) NOT NULL COMMENT '用户名',
  `password` varchar(128) NOT NULL COMMENT '密码',
  `salt` varchar(64) DEFAULT NULL COMMENT '盐',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(128) DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(500) DEFAULT NULL COMMENT '头像',
  `nickname` varchar(64) DEFAULT NULL COMMENT '昵称',
  `gender` tinyint DEFAULT 0 COMMENT '性别(0-未知 1-男 2-女)',
  `birthday` date DEFAULT NULL COMMENT '生日',
  `member_level_id` bigint DEFAULT NULL COMMENT '会员等级ID',
  `points` int NOT NULL DEFAULT 0 COMMENT '积分',
  `growth` int NOT NULL DEFAULT 0 COMMENT '成长值',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_member_level_id` (`member_level_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='C端用户表';

-- ========================================
-- 3. 用户收货地址表
-- ========================================
DROP TABLE IF EXISTS `ums_user_address`;
CREATE TABLE `ums_user_address` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `receiver_name` varchar(32) NOT NULL COMMENT '收货人姓名',
  `receiver_phone` varchar(20) NOT NULL COMMENT '收货人电话',
  `province` varchar(32) DEFAULT NULL COMMENT '省',
  `city` varchar(32) DEFAULT NULL COMMENT '市',
  `district` varchar(32) DEFAULT NULL COMMENT '区',
  `detail_address` varchar(500) NOT NULL COMMENT '详细地址',
  `is_default` tinyint NOT NULL DEFAULT 0 COMMENT '是否默认(0-否 1-是)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户收货地址表';

-- ========================================
-- 4. 用户收藏表
-- ========================================
DROP TABLE IF EXISTS `ums_user_favorite`;
CREATE TABLE `ums_user_favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `product_name` varchar(255) DEFAULT NULL COMMENT '商品名称',
  `product_image` varchar(500) DEFAULT NULL COMMENT '商品图片',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户收藏表';

-- ========================================
-- 5. 用户浏览足迹表
-- ========================================
DROP TABLE IF EXISTS `ums_user_footprint`;
CREATE TABLE `ums_user_footprint` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户浏览足迹表';

-- ========================================
-- 5.1 用户购物车表
-- ========================================
DROP TABLE IF EXISTS `ums_user_cart`;
CREATE TABLE `ums_user_cart` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `spu_id` bigint NOT NULL COMMENT '商品SPU ID',
  `sku_id` bigint NOT NULL COMMENT '商品SKU ID',
  `product_name` varchar(255) DEFAULT NULL COMMENT '商品名称',
  `product_image` varchar(500) DEFAULT NULL COMMENT '商品图片',
  `spec_values` varchar(500) DEFAULT NULL COMMENT '规格值(JSON)',
  `price` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品价格',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '商品数量',
  `checked` tinyint NOT NULL DEFAULT 0 COMMENT '是否选中(0-未选中 1-选中)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_sku` (`user_id`, `sku_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_sku_id` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户购物车表';

-- ========================================
-- 6. 管理员表
-- ========================================
DROP TABLE IF EXISTS `ums_admin`;
CREATE TABLE `ums_admin` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(64) NOT NULL COMMENT '用户名',
  `password` varchar(128) NOT NULL COMMENT '密码',
  `salt` varchar(64) DEFAULT NULL COMMENT '盐',
  `nickname` varchar(64) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(500) DEFAULT NULL COMMENT '头像',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(128) DEFAULT NULL COMMENT '邮箱',
  `dept_id` bigint DEFAULT NULL COMMENT '部门ID',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- ========================================
-- 7. 角色表
-- ========================================
DROP TABLE IF EXISTS `ums_role`;
CREATE TABLE `ums_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(64) NOT NULL COMMENT '角色名称',
  `code` varchar(64) NOT NULL COMMENT '角色编码',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ========================================
-- 8. 菜单表
-- ========================================
DROP TABLE IF EXISTS `ums_menu`;
CREATE TABLE `ums_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父级ID',
  `name` varchar(64) NOT NULL COMMENT '菜单名称',
  `path` varchar(255) DEFAULT NULL COMMENT '路由路径',
  `component` varchar(255) DEFAULT NULL COMMENT '组件路径',
  `perms` varchar(128) DEFAULT NULL COMMENT '权限标识',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '类型(1-目录 2-菜单 3-按钮)',
  `icon` varchar(64) DEFAULT NULL COMMENT '菜单图标',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单表';

-- ========================================
-- 9. 管理员角色关联表
-- ========================================
DROP TABLE IF EXISTS `ums_admin_role`;
CREATE TABLE `ums_admin_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `admin_id` bigint NOT NULL COMMENT '管理员ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_role` (`admin_id`, `role_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员角色关联表';

--- ========================================
--- 10. 角色菜单关联表
--- ========================================
DROP TABLE IF EXISTS `ums_role_menu`;
CREATE TABLE `ums_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`),
  KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色菜单关联表';

-- ========================================
-- 11. 操作日志表
-- ========================================
DROP TABLE IF EXISTS `ums_operation_log`;
CREATE TABLE `ums_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `admin_id` bigint DEFAULT NULL COMMENT '管理员ID',
  `username` varchar(64) DEFAULT NULL COMMENT '用户名',
  `title` varchar(255) DEFAULT NULL COMMENT '操作标题',
  `business_type` int DEFAULT 0 COMMENT '业务类型',
  `method` varchar(255) DEFAULT NULL COMMENT '方法名',
  `request_method` varchar(10) DEFAULT NULL COMMENT '请求方式',
  `request_url` varchar(500) DEFAULT NULL COMMENT '请求URL',
  `request_params` text COMMENT '请求参数',
  `response_result` text COMMENT '响应结果',
  `cost_time` bigint DEFAULT NULL COMMENT '耗时(ms)',
  `ip` varchar(64) DEFAULT NULL COMMENT 'IP地址',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-失败 1-成功)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_admin_id` (`admin_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ========================================
-- 12. 商品分类表
-- ========================================
DROP TABLE IF EXISTS `pms_category`;
CREATE TABLE `pms_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父分类ID',
  `name` varchar(64) NOT NULL COMMENT '分类名称',
  `level` tinyint NOT NULL DEFAULT 1 COMMENT '分类层级',
  `icon` varchar(500) DEFAULT NULL COMMENT '分类图标',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- ========================================
-- 13. 商品SPU表
-- ========================================
DROP TABLE IF EXISTS `pms_product_spu`;
CREATE TABLE `pms_product_spu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) NOT NULL COMMENT '商品名称',
  `category_id` bigint DEFAULT NULL COMMENT '分类ID',
  `brand_id` bigint DEFAULT NULL COMMENT '品牌ID',
  `description` text COMMENT '商品描述',
  `main_image` varchar(500) DEFAULT NULL COMMENT '主图',
  `images` text COMMENT '商品图片(JSON数组)',
  `sale_count` int NOT NULL DEFAULT 0 COMMENT '销量',
  `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览量',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-下架 1-上架)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_brand_id` (`brand_id`),
  KEY `idx_status` (`status`),
  KEY `idx_sale_count` (`sale_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品SPU表';

-- ========================================
-- 14. 商品SKU表
-- ========================================
DROP TABLE IF EXISTS `pms_product_sku`;
CREATE TABLE `pms_product_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `spu_id` bigint NOT NULL COMMENT 'SPU ID',
  `sku_name` varchar(255) DEFAULT NULL COMMENT 'SKU名称',
  `spec_values` varchar(500) DEFAULT NULL COMMENT '规格值(JSON)',
  `price` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '售价',
  `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `stock` int NOT NULL DEFAULT 0 COMMENT '库存',
  `lock_stock` int NOT NULL DEFAULT 0 COMMENT '锁定库存',
  `image` varchar(500) DEFAULT NULL COMMENT 'SKU图片',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  KEY `idx_spu_id` (`spu_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品SKU表';

-- ========================================
-- 15. 商品规格表
-- ========================================
DROP TABLE IF EXISTS `pms_product_spec`;
CREATE TABLE `pms_product_spec` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `spu_id` bigint NOT NULL COMMENT 'SPU ID',
  `spec_name` varchar(64) NOT NULL COMMENT '规格名称',
  `spec_values` text COMMENT '规格值(JSON数组)',
  PRIMARY KEY (`id`),
  KEY `idx_spu_id` (`spu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品规格表';

-- ========================================
-- 16. 订单表
-- ========================================
DROP TABLE IF EXISTS `oms_order`;
CREATE TABLE `oms_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(64) NOT NULL COMMENT '订单编号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `total_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
  `pay_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
  `freight_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '运费金额',
  `discount_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
  `pay_type` tinyint DEFAULT NULL COMMENT '支付方式(1-支付宝 2-微信 3-银行卡)',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '订单状态(0-待付款 1-待发货 2-待收货 3-已完成 4-已取消 5-售后中)',
  `receiver_name` varchar(32) DEFAULT NULL COMMENT '收货人姓名',
  `receiver_phone` varchar(20) DEFAULT NULL COMMENT '收货人电话',
  `receiver_address` varchar(500) DEFAULT NULL COMMENT '收货地址',
  `remark` varchar(500) DEFAULT NULL COMMENT '订单备注',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `delivery_time` datetime DEFAULT NULL COMMENT '发货时间',
  `delivery_company` varchar(64) DEFAULT NULL COMMENT '快递公司',
  `delivery_no` varchar(64) DEFAULT NULL COMMENT '快递单号',
  `receive_time` datetime DEFAULT NULL COMMENT '收货时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
  `coupon_id` bigint DEFAULT NULL COMMENT '优惠券ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ========================================
-- 17. 订单明细表
-- ========================================
DROP TABLE IF EXISTS `oms_order_item`;
CREATE TABLE `oms_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_no` varchar(64) NOT NULL COMMENT '订单编号',
  `spu_id` bigint NOT NULL COMMENT 'SPU ID',
  `sku_id` bigint NOT NULL COMMENT 'SKU ID',
  `product_name` varchar(255) NOT NULL COMMENT '商品名称',
  `product_image` varchar(500) DEFAULT NULL COMMENT '商品图片',
  `spec_values` varchar(500) DEFAULT NULL COMMENT '规格值(JSON)',
  `price` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '单价',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '数量',
  `total_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '小计金额',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_sku_id` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- ========================================
-- 18. 售后表
-- ========================================
DROP TABLE IF EXISTS `oms_order_return`;
CREATE TABLE `oms_order_return` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_no` varchar(64) NOT NULL COMMENT '订单编号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `return_no` varchar(64) NOT NULL COMMENT '售后单号',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '类型(1-退款 2-退货退款 3-换货)',
  `reason` varchar(255) DEFAULT NULL COMMENT '售后原因',
  `description` text COMMENT '问题描述',
  `images` text COMMENT '凭证图片(JSON数组)',
  `amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0-待处理 1-处理中 2-已完成 3-已拒绝)',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_return_no` (`return_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='售后表';

-- ========================================
-- 19. 优惠券表
-- ========================================
DROP TABLE IF EXISTS `sms_coupon`;
CREATE TABLE `sms_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(128) NOT NULL COMMENT '优惠券名称',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '类型(1-满减券 2-折扣券 3-无门槛券)',
  `discount_type` tinyint NOT NULL DEFAULT 1 COMMENT '折扣类型(1-金额 2-折扣)',
  `discount_value` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠值',
  `min_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '使用门槛',
  `total_count` int NOT NULL DEFAULT 0 COMMENT '总数量',
  `used_count` int NOT NULL DEFAULT 0 COMMENT '已使用数量',
  `receive_count` int NOT NULL DEFAULT 0 COMMENT '已领取数量',
  `per_user_limit` int NOT NULL DEFAULT 1 COMMENT '每人限领数量',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `use_scope` tinyint NOT NULL DEFAULT 0 COMMENT '使用范围(0-全场通用 1-指定分类 2-指定商品)',
  `product_ids` text COMMENT '指定商品ID(JSON数组)',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_start_end_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- ========================================
-- 20. 用户优惠券表
-- ========================================
DROP TABLE IF EXISTS `sms_user_coupon`;
CREATE TABLE `sms_user_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `coupon_id` bigint NOT NULL COMMENT '优惠券ID',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0-未使用 1-已使用 2-已过期)',
  `get_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time` datetime DEFAULT NULL COMMENT '使用时间',
  `order_id` bigint DEFAULT NULL COMMENT '使用订单ID',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_coupon_id` (`coupon_id`),
  KEY `idx_user_coupon` (`user_id`, `coupon_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

-- ========================================
-- 21. 秒杀活动表
-- ========================================
DROP TABLE IF EXISTS `sms_seckill_activity`;
CREATE TABLE `sms_seckill_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(128) NOT NULL COMMENT '活动名称',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_start_end_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='秒杀活动表';

-- ========================================
-- 22. 秒杀商品表
-- ========================================
DROP TABLE IF EXISTS `sms_seckill_sku`;
CREATE TABLE `sms_seckill_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_id` bigint NOT NULL COMMENT '活动ID',
  `spu_id` bigint NOT NULL COMMENT 'SPU ID',
  `sku_id` bigint NOT NULL COMMENT 'SKU ID',
  `seckill_price` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '秒杀价',
  `seckill_stock` int NOT NULL DEFAULT 0 COMMENT '秒杀库存',
  `original_stock` int NOT NULL DEFAULT 0 COMMENT '原库存',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_sku_id` (`sku_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='秒杀商品表';

-- ========================================
-- 23. 营销活动表（满减满折）
-- ========================================
DROP TABLE IF EXISTS `sms_promotion`;
CREATE TABLE `sms_promotion` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(128) NOT NULL COMMENT '活动名称',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '类型(1-满减 2-满折)',
  `rule_json` text COMMENT '规则(JSON)',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-未删除 1-已删除)',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_start_end_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='营销活动表';

-- ========================================
-- 24. 支付记录表
-- ========================================
DROP TABLE IF EXISTS `pms_payment_record`;
CREATE TABLE `pms_payment_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_no` varchar(64) NOT NULL COMMENT '订单编号',
  `pay_no` varchar(128) DEFAULT NULL COMMENT '支付流水号',
  `pay_type` tinyint NOT NULL COMMENT '支付方式(1-支付宝 2-微信 3-银行卡)',
  `amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '支付金额',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0-待支付 1-支付成功 2-支付失败)',
  `callback_time` datetime DEFAULT NULL COMMENT '回调时间',
  `callback_data` text COMMENT '回调数据',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pay_no` (`pay_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付记录表';

-- ========================================
-- 25. 退款记录表
-- ========================================
DROP TABLE IF EXISTS `pms_refund_record`;
CREATE TABLE `pms_refund_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_no` varchar(64) NOT NULL COMMENT '订单编号',
  `refund_no` varchar(128) NOT NULL COMMENT '退款单号',
  `pay_no` varchar(128) DEFAULT NULL COMMENT '原支付流水号',
  `refund_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `refund_reason` varchar(500) DEFAULT NULL COMMENT '退款原因',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0-退款中 1-退款成功 2-退款失败)',
  `callback_time` datetime DEFAULT NULL COMMENT '回调时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_refund_no` (`refund_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='退款记录表';

-- ========================================
-- 初始化数据
-- ========================================

-- 会员等级数据
INSERT INTO `ums_member_level` (`id`, `name`, `growth_point`, `discount`, `free_shipping_point`, `privilege`) VALUES
(1, '普通会员', 0, 100.00, 99.00, '生日礼包'),
(2, '白银会员', 1000, 98.00, 89.00, '生日礼包,专属客服'),
(3, '黄金会员', 5000, 95.00, 79.00, '生日礼包,专属客服,优先发货'),
(4, '铂金会员', 10000, 92.00, 69.00, '生日礼包,专属客服,优先发货,免运费券'),
(5, '钻石会员', 50000, 88.00, 0.00, '生日礼包,专属客服,优先发货,免运费券,专属折扣');

-- 管理员数据 (admin/admin123)
-- 密码使用BCrypt加密: admin123 -> $2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2
INSERT INTO `ums_admin` (`id`, `username`, `password`, `salt`, `nickname`, `avatar`, `phone`, `email`, `dept_id`, `status`) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', NULL, '超级管理员', NULL, '13800138000', 'admin@example.com', NULL, 1);

-- 角色数据
INSERT INTO `ums_role` (`id`, `name`, `code`, `description`, `sort`, `status`) VALUES
(1, '超级管理员', 'admin', '拥有所有权限', 1, 1),
(2, '运营管理员', 'operation', '运营管理权限', 2, 1),
(3, '商品管理员', 'goods', '商品管理权限', 3, 1),
(4, '订单管理员', 'order', '订单管理权限', 4, 1),
(5, '财务管理员', 'finance', '财务管理权限', 5, 1);

-- 菜单数据
INSERT INTO `ums_menu` (`id`, `parent_id`, `name`, `path`, `component`, `perms`, `type`, `icon`, `sort`, `status`) VALUES
-- 一级目录
(1, 0, '系统管理', '/system', NULL, NULL, 1, 'setting', 1, 1),
(2, 0, '商品管理', '/goods', NULL, NULL, 1, 'goods', 2, 1),
(3, 0, '订单管理', '/order', NULL, NULL, 1, 'order', 3, 1),
(4, 0, '用户管理', '/user', NULL, NULL, 1, 'user', 4, 1),
(5, 0, '营销管理', '/marketing', NULL, NULL, 1, 'marketing', 5, 1),

-- 系统管理子菜单
(11, 1, '管理员管理', '/system/admin', 'system/admin/index', 'system:admin:list', 2, 'admin', 1, 1),
(12, 1, '角色管理', '/system/role', 'system/role/index', 'system:role:list', 2, 'role', 2, 1),
(13, 1, '菜单管理', '/system/menu', 'system/menu/index', 'system:menu:list', 2, 'menu', 3, 1),
(14, 1, '操作日志', '/system/log', 'system/log/index', 'system:log:list', 2, 'log', 4, 1),

-- 商品管理子菜单
(21, 2, '商品列表', '/goods/list', 'goods/list/index', 'goods:list', 2, 'list', 1, 1),
(22, 2, '商品分类', '/goods/category', 'goods/category/index', 'goods:category:list', 2, 'category', 2, 1),
(23, 2, '商品规格', '/goods/spec', 'goods/spec/index', 'goods:spec:list', 2, 'spec', 3, 1),

-- 订单管理子菜单
(31, 3, '订单列表', '/order/list', 'order/list/index', 'order:list', 2, 'order-list', 1, 1),
(32, 3, '售后管理', '/order/return', 'order/return/index', 'order:return:list', 2, 'return', 2, 1),

-- 用户管理子菜单
(41, 4, '会员列表', '/user/list', 'user/list/index', 'user:list', 2, 'user-list', 1, 1),
(42, 4, '会员等级', '/user/level', 'user/level/index', 'user:level:list', 2, 'level', 2, 1),

-- 营销管理子菜单
(51, 5, '优惠券管理', '/marketing/coupon', 'marketing/coupon/index', 'marketing:coupon:list', 2, 'coupon', 1, 1),
(52, 5, '秒杀活动', '/marketing/seckill', 'marketing/seckill/index', 'marketing:seckill:list', 2, 'seckill', 2, 1),
(53, 5, '营销活动', '/marketing/promotion', 'marketing/promotion/index', 'marketing:promotion:list', 2, 'promotion', 3, 1),

-- 按钮权限
(101, 11, '新增管理员', NULL, NULL, 'system:admin:add', 3, NULL, 1, 1),
(102, 11, '修改管理员', NULL, NULL, 'system:admin:update', 3, NULL, 2, 1),
(103, 11, '删除管理员', NULL, NULL, 'system:admin:delete', 3, NULL, 3, 1),
(104, 12, '新增角色', NULL, NULL, 'system:role:add', 3, NULL, 1, 1),
(105, 12, '修改角色', NULL, NULL, 'system:role:update', 3, NULL, 2, 1),
(106, 12, '删除角色', NULL, NULL, 'system:role:delete', 3, NULL, 3, 1),
(107, 13, '新增菜单', NULL, NULL, 'system:menu:add', 3, NULL, 1, 1),
(108, 13, '修改菜单', NULL, NULL, 'system:menu:update', 3, NULL, 2, 1),
(109, 13, '删除菜单', NULL, NULL, 'system:menu:delete', 3, NULL, 3, 1),
(110, 21, '新增商品', NULL, NULL, 'goods:add', 3, NULL, 1, 1),
(111, 21, '修改商品', NULL, NULL, 'goods:update', 3, NULL, 2, 1),
(112, 21, '删除商品', NULL, NULL, 'goods:delete', 3, NULL, 3, 1),
(113, 22, '新增分类', NULL, NULL, 'goods:category:add', 3, NULL, 1, 1),
(114, 22, '修改分类', NULL, NULL, 'goods:category:update', 3, NULL, 2, 1),
(115, 22, '删除分类', NULL, NULL, 'goods:category:delete', 3, NULL, 3, 1),
(116, 51, '新增优惠券', NULL, NULL, 'marketing:coupon:add', 3, NULL, 1, 1),
(117, 51, '修改优惠券', NULL, NULL, 'marketing:coupon:update', 3, NULL, 2, 1),
(118, 51, '删除优惠券', NULL, NULL, 'marketing:coupon:delete', 3, NULL, 3, 1);

-- 管理员角色关联
INSERT INTO `ums_admin_role` (`admin_id`, `role_id`) VALUES
(1, 1);

-- 角色菜单关联 (超级管理员拥有所有菜单)
INSERT INTO `ums_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM ums_menu;

-- 商品分类数据
INSERT INTO `pms_category` (`id`, `parent_id`, `name`, `level`, `sort`, `status`) VALUES
-- 一级分类
(1, 0, '手机数码', 1, 1, 1),
(2, 0, '电脑办公', 1, 2, 1),
(3, 0, '家用电器', 1, 3, 1),
(4, 0, '服装鞋帽', 1, 4, 1),
(5, 0, '美妆个护', 1, 5, 1),
(6, 0, '食品生鲜', 1, 6, 1),
(7, 0, '母婴玩具', 1, 7, 1),
(8, 0, '家居家装', 1, 8, 1),

-- 手机数码子分类
(11, 1, '手机', 2, 1, 1),
(12, 1, '平板电脑', 2, 2, 1),
(13, 1, '智能手表', 2, 3, 1),
(14, 1, '耳机音响', 2, 4, 1),

-- 电脑办公子分类
(21, 2, '笔记本电脑', 2, 1, 1),
(22, 2, '台式电脑', 2, 2, 1),
(23, 2, '办公设备', 2, 3, 1),

-- 家用电器子分类
(31, 3, '冰箱', 2, 1, 1),
(32, 3, '洗衣机', 2, 2, 1),
(33, 3, '空调', 2, 3, 1),
(34, 3, '电视', 2, 4, 1),

-- 服装鞋帽子分类
(41, 4, '男装', 2, 1, 1),
(42, 4, '女装', 2, 2, 1),
(43, 4, '鞋靴', 2, 3, 1),
(44, 4, '箱包', 2, 4, 1);

-- 商品SPU数据
INSERT INTO `pms_product_spu` (`id`, `name`, `category_id`, `brand_id`, `description`, `main_image`, `images`, `sale_count`, `view_count`, `status`) VALUES
(1, 'iPhone 15 Pro Max 256GB 原色钛金属', 11, 1, '全新A17 Pro芯片，钛金属设计，专业级摄像系统', 'https://example.com/iphone15-1.jpg', '["https://example.com/iphone15-1.jpg","https://example.com/iphone15-2.jpg","https://example.com/iphone15-3.jpg"]', 1520, 85600, 1),
(2, '华为Mate 60 Pro 12GB+512GB 雅丹黑', 11, 2, '麒麟芯片回归，卫星通话，超可靠玄武架构', 'https://example.com/mate60-1.jpg', '["https://example.com/mate60-1.jpg","https://example.com/mate60-2.jpg"]', 2380, 125800, 1),
(3, '小米14 Ultra 16GB+512GB 黑色', 11, 3, '徕卡光学Summilux镜头，骁龙8 Gen3处理器', 'https://example.com/mi14-1.jpg', '["https://example.com/mi14-1.jpg","https://example.com/mi14-2.jpg"]', 890, 56200, 1),
(4, 'MacBook Pro 14英寸 M3 Pro 18GB+512GB', 21, 1, 'M3 Pro芯片，Liquid Retina XDR显示屏', 'https://example.com/macbook-1.jpg', '["https://example.com/macbook-1.jpg","https://example.com/macbook-2.jpg"]', 456, 32100, 1),
(5, '联想ThinkPad X1 Carbon Gen 11', 21, 4, '英特尔酷睿i7，超轻薄商务本', 'https://example.com/thinkpad-1.jpg', '["https://example.com/thinkpad-1.jpg"]', 320, 18500, 1),
(6, '海尔对开门冰箱 520升 变频风冷', 31, 5, '520L大容量，变频节能，风冷无霜', 'https://example.com/fridge-1.jpg', '["https://example.com/fridge-1.jpg"]', 560, 23400, 1),
(7, '格力空调 1.5匹 变频冷暖 一级能效', 33, 6, '一级能效，变频节能，静音设计', 'https://example.com/ac-1.jpg', '["https://example.com/ac-1.jpg"]', 1200, 45600, 1),
(8, 'Nike Air Force 1 低帮运动鞋 白色', 43, 7, '经典款空军一号，百搭时尚', 'https://example.com/nike-1.jpg', '["https://example.com/nike-1.jpg"]', 3500, 78900, 1);

-- 商品规格数据
INSERT INTO `pms_product_spec` (`spu_id`, `spec_name`, `spec_values`) VALUES
(1, '颜色', '["原色钛金属","蓝色钛金属","白色钛金属","黑色钛金属"]'),
(1, '存储容量', '["256GB","512GB","1TB"]'),
(2, '颜色', '["雅丹黑","雅川青","白沙银","南糯紫"]'),
(2, '存储容量', '["256GB","512GB","1TB"]'),
(3, '颜色', '["黑色","白色","钛金属特别版"]'),
(3, '存储容量', '["256GB","512GB","1TB"]'),
(4, '颜色', '["深空灰","银色"]'),
(4, '存储容量', '["512GB","1TB","2TB"]'),
(5, '颜色', '["黑色"]'),
(5, '存储容量', '["512GB","1TB"]'),
(6, '颜色', '["银色","金色","黑色"]'),
(6, '容量', '["520升","580升","620升"]'),
(7, '颜色', '["白色","金色"]'),
(7, '匹数', '["1匹","1.5匹","2匹"]'),
(8, '颜色', '["白色","黑色","红黑"]'),
(8, '尺码', '["39","40","41","42","43","44"]');

-- 商品SKU数据
INSERT INTO `pms_product_sku` (`spu_id`, `sku_name`, `spec_values`, `price`, `original_price`, `stock`, `image`, `status`) VALUES
-- iPhone 15 Pro Max
(1, 'iPhone 15 Pro Max 256GB 原色钛金属', '{"颜色":"原色钛金属","存储容量":"256GB"}', 9999.00, 10999.00, 500, 'https://example.com/iphone15-1.jpg', 1),
(1, 'iPhone 15 Pro Max 512GB 原色钛金属', '{"颜色":"原色钛金属","存储容量":"512GB"}', 11999.00, 12999.00, 300, 'https://example.com/iphone15-1.jpg', 1),
(1, 'iPhone 15 Pro Max 256GB 蓝色钛金属', '{"颜色":"蓝色钛金属","存储容量":"256GB"}', 9999.00, 10999.00, 400, 'https://example.com/iphone15-2.jpg', 1),
(1, 'iPhone 15 Pro Max 512GB 蓝色钛金属', '{"颜色":"蓝色钛金属","存储容量":"512GB"}', 11999.00, 12999.00, 200, 'https://example.com/iphone15-2.jpg', 1),

-- 华为Mate 60 Pro
(2, '华为Mate 60 Pro 12GB+256GB 雅丹黑', '{"颜色":"雅丹黑","存储容量":"256GB"}', 6999.00, 7499.00, 800, 'https://example.com/mate60-1.jpg', 1),
(2, '华为Mate 60 Pro 12GB+512GB 雅丹黑', '{"颜色":"雅丹黑","存储容量":"512GB"}', 7999.00, 8499.00, 500, 'https://example.com/mate60-1.jpg', 1),
(2, '华为Mate 60 Pro 12GB+256GB 雅川青', '{"颜色":"雅川青","存储容量":"256GB"}', 6999.00, 7499.00, 600, 'https://example.com/mate60-2.jpg', 1),
(2, '华为Mate 60 Pro 12GB+512GB 雅川青', '{"颜色":"雅川青","存储容量":"512GB"}', 7999.00, 8499.00, 400, 'https://example.com/mate60-2.jpg', 1),

-- 小米14 Ultra
(3, '小米14 Ultra 16GB+256GB 黑色', '{"颜色":"黑色","存储容量":"256GB"}', 5999.00, 6499.00, 300, 'https://example.com/mi14-1.jpg', 1),
(3, '小米14 Ultra 16GB+512GB 黑色', '{"颜色":"黑色","存储容量":"512GB"}', 6499.00, 6999.00, 200, 'https://example.com/mi14-1.jpg', 1),
(3, '小米14 Ultra 16GB+256GB 白色', '{"颜色":"白色","存储容量":"256GB"}', 5999.00, 6499.00, 250, 'https://example.com/mi14-2.jpg', 1),

-- MacBook Pro
(4, 'MacBook Pro 14英寸 M3 Pro 18GB+512GB 深空灰', '{"颜色":"深空灰","存储容量":"512GB"}', 16999.00, 17999.00, 100, 'https://example.com/macbook-1.jpg', 1),
(4, 'MacBook Pro 14英寸 M3 Pro 18GB+1TB 深空灰', '{"颜色":"深空灰","存储容量":"1TB"}', 19999.00, 20999.00, 80, 'https://example.com/macbook-1.jpg', 1),
(4, 'MacBook Pro 14英寸 M3 Pro 18GB+512GB 银色', '{"颜色":"银色","存储容量":"512GB"}', 16999.00, 17999.00, 120, 'https://example.com/macbook-2.jpg', 1),

-- ThinkPad X1 Carbon
(5, 'ThinkPad X1 Carbon Gen 11 i7/16G/512G', '{"颜色":"黑色","存储容量":"512GB"}', 11999.00, 12999.00, 150, 'https://example.com/thinkpad-1.jpg', 1),

-- 海尔冰箱
(6, '海尔对开门冰箱 520升 银色', '{"颜色":"银色","容量":"520升"}', 3999.00, 4599.00, 200, 'https://example.com/fridge-1.jpg', 1),

-- 格力空调
(7, '格力空调 1.5匹 白色', '{"颜色":"白色","匹数":"1.5匹"}', 2999.00, 3499.00, 500, 'https://example.com/ac-1.jpg', 1),

-- Nike Air Force 1
(8, 'Nike Air Force 1 低帮 白色 42码', '{"颜色":"白色","尺码":"42"}', 799.00, 899.00, 1000, 'https://example.com/nike-1.jpg', 1),
(8, 'Nike Air Force 1 低帮 白色 43码', '{"颜色":"白色","尺码":"43"}', 799.00, 899.00, 800, 'https://example.com/nike-1.jpg', 1),
(8, 'Nike Air Force 1 低帮 白色 41码', '{"颜色":"白色","尺码":"41"}', 799.00, 899.00, 900, 'https://example.com/nike-1.jpg', 1);

-- 优惠券数据
INSERT INTO `sms_coupon` (`id`, `name`, `type`, `discount_type`, `discount_value`, `min_amount`, `total_count`, `used_count`, `receive_count`, `per_user_limit`, `start_time`, `end_time`, `use_scope`, `product_ids`, `status`) VALUES
(1, '新人专享10元券', 1, 1, 10.00, 0.00, 10000, 150, 2300, 1, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 0, NULL, 1),
(2, '满100减20优惠券', 1, 1, 20.00, 100.00, 5000, 800, 3200, 3, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 0, NULL, 1),
(3, '满500减50优惠券', 1, 1, 50.00, 500.00, 3000, 450, 1800, 2, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 0, NULL, 1),
(4, '8折优惠券', 2, 2, 80.00, 200.00, 2000, 200, 800, 1, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 1, '[1,2,3]', 1),
(5, '数码专享满1000减100', 1, 1, 100.00, 1000.00, 1000, 120, 500, 1, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 2, '[1,2,3,4,5]', 1);

-- 秒杀活动数据
INSERT INTO `sms_seckill_activity` (`id`, `name`, `start_time`, `end_time`, `status`) VALUES
(1, '618大促秒杀场', '2025-06-18 00:00:00', '2025-06-18 23:59:59', 1),
(2, '双十一秒杀场', '2025-11-11 00:00:00', '2025-11-11 23:59:59', 1),
(3, '每日秒杀', '2025-01-01 00:00:00', '2026-12-31 23:59:59', 1);

-- 秒杀商品数据
INSERT INTO `sms_seckill_sku` (`activity_id`, `spu_id`, `sku_id`, `seckill_price`, `seckill_stock`, `original_stock`, `sort`, `status`) VALUES
(3, 1, 1, 8999.00, 50, 500, 1, 1),
(3, 2, 5, 5999.00, 100, 800, 2, 1),
(3, 8, 20, 599.00, 200, 1000, 3, 1);

-- 营销活动数据
INSERT INTO `sms_promotion` (`id`, `name`, `type`, `rule_json`, `start_time`, `end_time`, `status`) VALUES
(1, '全场满减', 1, '[{"min":200,"reduce":20},{"min":500,"reduce":60},{"min":1000,"reduce":150}]', '2024-01-01 00:00:00', '2026-12-31 23:59:59', 1),
(2, '数码专区满折', 2, '[{"min":2,"discount":95},{"min":3,"discount":90}]', '2024-01-01 00:00:00', '2026-12-31 23:59:59', 1);

-- C端用户测试数据 (密码都是 123456)
-- BCrypt: 123456 -> $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi
INSERT INTO `ums_user` (`id`, `username`, `password`, `salt`, `phone`, `email`, `avatar`, `nickname`, `gender`, `birthday`, `member_level_id`, `points`, `growth`, `status`) VALUES
(1, 'testuser1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', NULL, '13900139001', 'user1@example.com', NULL, '测试用户1', 1, '1990-01-01', 1, 100, 500, 1),
(2, 'testuser2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', NULL, '13900139002', 'user2@example.com', NULL, '测试用户2', 2, '1995-05-15', 2, 500, 1500, 1),
(3, 'testuser3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', NULL, '13900139003', 'user3@example.com', NULL, '测试用户3', 1, '1988-08-20', 3, 2000, 8000, 1);

-- 用户收货地址数据
INSERT INTO `ums_user_address` (`user_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `is_default`) VALUES
(1, '张三', '13900139001', '浙江省', '杭州市', '西湖区', '文三路100号某某小区1栋101室', 1),
(1, '张三', '13900139001', '浙江省', '杭州市', '滨江区', '网商路200号某某大厦A座', 0),
(2, '李四', '13900139002', '北京市', '北京市', '朝阳区', '建国路88号某某中心B座2001', 1),
(3, '王五', '13900139003', '上海市', '上海市', '浦东新区', '陆家嘴环路1000号', 1);

SET FOREIGN_KEY_CHECKS = 1;
