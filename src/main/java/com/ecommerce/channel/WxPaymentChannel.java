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
public class WxPaymentChannel implements PaymentChannel {

    private static final Logger log = LoggerFactory.getLogger(WxPaymentChannel.class);

    @Resource
    private PaymentConfig paymentConfig;

    @Override
    public Integer getPayType() {
        return PayTypeEnum.WECHAT.getCode();
    }

    @Override
    public Map<String, Object> createPayOrder(PmsPaymentRecord paymentRecord) {
        log.info("模拟微信支付统一下单，paymentNo: {}, amount: {}",
                paymentRecord.getPaymentNo(), paymentRecord.getPayAmount());

        Map<String, Object> payParams = new HashMap<>();
        payParams.put("appId", paymentConfig.getWxPay().getAppId());
        payParams.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        payParams.put("nonceStr", generateNonceStr());
        payParams.put("package", "prepay_id=" + paymentRecord.getPaymentNo());
        payParams.put("signType", "MD5");
        payParams.put("paySign", generatePaySign(paymentRecord));
        payParams.put("qrCodeUrl", "https://api.mch.weixin.qq.com/pay/qrcode?paymentNo=" + paymentRecord.getPaymentNo());

        return payParams;
    }

    @Override
    public boolean verifyCallback(PayCallbackDTO callbackDTO) {
        log.info("模拟微信支付回调验签，paymentNo: {}", callbackDTO.getPaymentNo());
        return true;
    }

    @Override
    public boolean refund(PmsRefundRecord refundRecord) {
        log.info("模拟微信支付退款，refundNo: {}, amount: {}",
                refundRecord.getRefundNo(), refundRecord.getRefundAmount());
        return true;
    }

    @Override
    public boolean verifyRefundCallback(Map<String, Object> callbackData) {
        log.info("模拟微信退款回调验签");
        return true;
    }

    private String generateNonceStr() {
        return String.valueOf(System.currentTimeMillis());
    }

    private String generatePaySign(PmsPaymentRecord paymentRecord) {
        return "MOCK_WX_PAY_SIGN_" + paymentRecord.getPaymentNo();
    }
}
