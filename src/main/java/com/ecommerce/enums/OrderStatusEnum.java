package com.ecommerce.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderStatusEnum {

    WAIT_PAY(0, "待支付"),
    WAIT_DELIVERY(1, "待发货"),
    WAIT_RECEIVE(2, "待收货"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消"),
    AFTER_SALE(5, "售后中");

    private final Integer code;
    private final String desc;

    public static OrderStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderStatusEnum item : values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        OrderStatusEnum statusEnum = getByCode(code);
        return statusEnum != null ? statusEnum.getDesc() : "";
    }
}
