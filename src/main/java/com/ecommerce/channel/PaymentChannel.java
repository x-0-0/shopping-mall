package com.ecommerce.channel;

import com.ecommerce.dto.PayCallbackDTO;
import com.ecommerce.entity.PmsPaymentRecord;
import com.ecommerce.entity.PmsRefundRecord;

import java.util.Map;

public interface PaymentChannel {

    Integer getPayType();

    Map<String, Object> createPayOrder(PmsPaymentRecord paymentRecord);

    boolean verifyCallback(PayCallbackDTO callbackDTO);

    boolean refund(PmsRefundRecord refundRecord);

    boolean verifyRefundCallback(Map<String, Object> callbackData);
}
