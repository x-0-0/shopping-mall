package com.ecommerce.mq;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.Serializable;
import java.time.LocalDateTime;

@Slf4j
@Component
public class MessageProducer {

    public static final String QUEUE_SMS = "sms";
    public static final String QUEUE_ORDER_NOTIFY = "order-notify";
    public static final String QUEUE_POINTS = "points";
    public static final String QUEUE_LOGISTICS = "logistics";

    @Resource
    private RedisMessageQueue redisMessageQueue;

    public boolean sendSmsMessage(String phone, String code) {
        try {
            SmsMessage message = new SmsMessage();
            message.setPhone(phone);
            message.setCode(code);
            message.setCreateTime(LocalDateTime.now());
            boolean result = redisMessageQueue.send(QUEUE_SMS, message);
            log.info("发送短信消息成功, phone: {}", phone);
            return result;
        } catch (Exception e) {
            log.warn("发送短信消息失败, phone: {}", phone, e);
            return false;
        }
    }

    public boolean sendOrderNotifyMessage(Long orderId) {
        try {
            OrderNotifyMessage message = new OrderNotifyMessage();
            message.setOrderId(orderId);
            message.setCreateTime(LocalDateTime.now());
            boolean result = redisMessageQueue.send(QUEUE_ORDER_NOTIFY, message);
            log.info("发送订单通知消息成功, orderId: {}", orderId);
            return result;
        } catch (Exception e) {
            log.warn("发送订单通知消息失败, orderId: {}", orderId, e);
            return false;
        }
    }

    public boolean sendPointsMessage(Long userId, Integer points) {
        try {
            PointsMessage message = new PointsMessage();
            message.setUserId(userId);
            message.setPoints(points);
            message.setCreateTime(LocalDateTime.now());
            boolean result = redisMessageQueue.send(QUEUE_POINTS, message);
            log.info("发送积分消息成功, userId: {}, points: {}", userId, points);
            return result;
        } catch (Exception e) {
            log.warn("发送积分消息失败, userId: {}, points: {}", userId, points, e);
            return false;
        }
    }

    public boolean sendLogisticsMessage(Long orderId) {
        try {
            LogisticsMessage message = new LogisticsMessage();
            message.setOrderId(orderId);
            message.setCreateTime(LocalDateTime.now());
            boolean result = redisMessageQueue.send(QUEUE_LOGISTICS, message);
            log.info("发送物流同步消息成功, orderId: {}", orderId);
            return result;
        } catch (Exception e) {
            log.warn("发送物流同步消息失败, orderId: {}", orderId, e);
            return false;
        }
    }

    @Data
    public static class SmsMessage implements Serializable {
        private static final long serialVersionUID = 1L;
        private String phone;
        private String code;
        private LocalDateTime createTime;
    }

    @Data
    public static class OrderNotifyMessage implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long orderId;
        private LocalDateTime createTime;
    }

    @Data
    public static class PointsMessage implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long userId;
        private Integer points;
        private LocalDateTime createTime;
    }

    @Data
    public static class LogisticsMessage implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long orderId;
        private LocalDateTime createTime;
    }
}
