package com.ecommerce.channel;

import com.ecommerce.config.PaymentConfig;
import com.ecommerce.dto.PayCallbackDTO;
import com.ecommerce.entity.PmsPaymentRecord;
import com.ecommerce.entity.PmsRefundRecord;
import com.ecommerce.enums.PayTypeEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Component
public class AliPaymentChannel implements PaymentChannel {

    private static final Logger log = LoggerFactory.getLogger(AliPaymentChannel.class);

    @Resource
    private PaymentConfig paymentConfig;

    @Override
    public Integer getPayType() {
        return PayTypeEnum.ALIPAY.getCode();
    }

    @Override
    public Map<String, Object> createPayOrder(PmsPaymentRecord paymentRecord) {
        log.info("模拟支付宝统一下单，paymentNo: {}, amount: {}",
                paymentRecord.getPaymentNo(), paymentRecord.getPayAmount());

        Map<String, Object> payParams = new HashMap<>();
        payParams.put("appId", paymentConfig.getAliPay().getAppId());
        payParams.put("outTradeNo", paymentRecord.getPaymentNo());
        payParams.put("totalAmount", paymentRecord.getPayAmount().toString());
        payParams.put("subject", paymentRecord.getSubject());
        payParams.put("notifyUrl", paymentConfig.getAliPay().getNotifyUrl());
        payParams.put("payUrl", "https://openapi.alipay.com/gateway.do?paymentNo=" + paymentRecord.getPaymentNo());
        payParams.put("sign", generateSign(paymentRecord));

        return payParams;
    }

    @Override
    public boolean verifyCallback(PayCallbackDTO callbackDTO) {
        log.info("模拟支付宝回调验签，paymentNo: {}", callbackDTO.getPaymentNo());
        return true;
    }

    @Override
    public boolean refund(PmsRefundRecord refundRecord) {
        log.info("模拟支付宝退款，refundNo: {}, amount: {}",
                refundRecord.getRefundNo(), refundRecord.getRefundAmount());
        return true;
    }

    @Override
    public boolean verifyRefundCallback(Map<String, Object> callbackData) {
        log.info("模拟支付宝退款回调验签");
        return true;
    }

    private String generateSign(PmsPaymentRecord paymentRecord) {
        return "MOCK_ALI_PAY_SIGN_" + paymentRecord.getPaymentNo();
    }
}
