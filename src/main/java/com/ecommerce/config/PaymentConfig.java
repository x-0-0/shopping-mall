package com.ecommerce.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "mall.payment")
public class PaymentConfig {

    private WxPayConfig wxPay = new WxPayConfig();

    private AliPayConfig aliPay = new AliPayConfig();

    private String notifyBaseUrl;

    private String returnBaseUrl;

    @Data
    public static class WxPayConfig {
        private String appId;
        private String mchId;
        private String apiKey;
        private String certPath;
        private String notifyUrl;
    }

    @Data
    public static class AliPayConfig {
        private String appId;
        private String privateKey;
        private String publicKey;
        private String gatewayUrl;
        private String notifyUrl;
    }
}
