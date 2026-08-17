package com.ecommerce.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RefundStatusEnum {

    PENDING(0, "待审核"),
    APPROVED(1, "审核通过"),
    PROCESSING(2, "退款中"),
    SUCCESS(3, "已退款"),
    FAILED(4, "退款失败"),
    REJECTED(5, "审核拒绝");

    private final Integer code;
    private final String desc;

    public static RefundStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (RefundStatusEnum item : values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        RefundStatusEnum statusEnum = getByCode(code);
        return statusEnum != null ? statusEnum.getDesc() : "";
    }
}
