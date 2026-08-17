package com.ecommerce.listener;

import com.ecommerce.service.OmsOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class OrderTimeoutListener extends KeyExpirationEventMessageListener {

    private static final Logger log = LoggerFactory.getLogger(OrderTimeoutListener.class);

    private static final String ORDER_TIMEOUT_PREFIX = "mall:order:timeout:";

    @Resource
    private OmsOrderService orderService;

    public OrderTimeoutListener(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }

    @Override
    protected void doHandleMessage(Message message) {
        String key = message.toString();
        log.info("Redis键过期通知，key: {}", key);

        if (key.startsWith(ORDER_TIMEOUT_PREFIX)) {
            String orderIdStr = key.substring(ORDER_TIMEOUT_PREFIX.length());
            try {
                Long orderId = Long.parseLong(orderIdStr);
                log.info("订单超时取消，orderId: {}", orderId);
                orderService.timeoutCancelOrder(orderId);
            } catch (Exception e) {
                log.error("订单超时取消失败，orderId: {}", orderIdStr, e);
            }
        }
    }
}
