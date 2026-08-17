package com.ecommerce.enums;

import lombok.Getter;

@Getter
public enum BusinessErrorCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "冲突"),
    VALIDATION_ERROR(422, "验证失败"),
    SERVER_ERROR(500, "服务器内部错误"),

    USER_NOT_FOUND(1001, "用户不存在"),
    USER_DISABLED(1002, "用户已禁用"),
    USER_NOT_LOGIN(1003, "请先登录"),
    USER_PASSWORD_ERROR(1004, "密码错误"),
    USER_VERIFY_CODE_ERROR(1005, "验证码错误"),
    USER_VERIFY_CODE_EXPIRED(1006, "验证码已过期"),
    USER_PHONE_EXISTS(1007, "手机号已注册"),
    USER_NOT_VERIFIED(1008, "用户未验证"),

    PRODUCT_NOT_FOUND(2001, "商品不存在"),
    PRODUCT_OFF_SHELF(2002, "商品已下架"),
    PRODUCT_STOCK_INSUFFICIENT(2003, "商品库存不足"),
    PRODUCT_SKU_NOT_FOUND(2004, "商品规格不存在"),

    ORDER_NOT_FOUND(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态错误"),
    ORDER_PAY_TIMEOUT(3003, "订单支付超时"),
    ORDER_REPEAT_SUBMIT(3004, "订单重复提交"),
    ORDER_ITEM_NOT_FOUND(3005, "订单项不存在"),

    COUPON_NOT_FOUND(4001, "优惠券不存在"),
    COUPON_INVALID(4002, "优惠券无效"),
    COUPON_EXPIRED(4003, "优惠券已过期"),
    COUPON_ALREADY_RECEIVED(4004, "优惠券已领取"),
    COUPON_NOT_AVAILABLE(4005, "优惠券暂不可用"),
    COUPON_USAGE_LIMIT(4006, "优惠券使用次数已达上限"),

    SECKILL_NOT_START(5001, "秒杀活动未开始"),
    SECKILL_ENDED(5002, "秒杀活动已结束"),
    SECKILL_STOCK_INSUFFICIENT(5003, "秒杀库存不足"),
    SECKILL_LIMIT_EXCEEDED(5004, "已达到限购数量"),
    SECKILL_ACTIVITY_NOT_FOUND(5005, "秒杀活动不存在"),

    RATE_LIMIT_EXCEEDED(6001, "请求过于频繁"),
    UPLOAD_FILE_ERROR(7001, "文件上传失败"),
    PAYMENT_ERROR(8001, "支付失败"),
    PAYMENT_TIMEOUT(8002, "支付超时"),
    PAYMENT_REPEAT(8003, "重复支付"),

    CART_NOT_FOUND(9001, "购物车不存在"),
    CART_ITEM_NOT_FOUND(9002, "购物车商品不存在"),

    ADDRESS_NOT_FOUND(10001, "收货地址不存在"),
    ADDRESS_DEFAULT_ERROR(10002, "默认地址操作失败"),

    FAVORITE_NOT_FOUND(11001, "收藏不存在"),

    SYSTEM_ERROR(99999, "系统错误");

    private final int code;
    private final String message;

    BusinessErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static BusinessErrorCode fromCode(int code) {
        for (BusinessErrorCode errorCode : values()) {
            if (errorCode.code == code) {
                return errorCode;
            }
        }
        return SYSTEM_ERROR;
    }
}