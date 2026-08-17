package com.ecommerce.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PayTypeEnum {

    WECHAT(1, "微信支付"),
    ALIPAY(2, "支付宝");

    private final Integer code;
    private final String desc;

    public static PayTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PayTypeEnum item : values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        PayTypeEnum typeEnum = getByCode(code);
        return typeEnum != null ? typeEnum.getDesc() : "";
    }
}
