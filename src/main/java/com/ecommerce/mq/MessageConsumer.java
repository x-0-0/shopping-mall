package com.ecommerce.mq;

import com.ecommerce.entity.OmsOrder;
import com.ecommerce.entity.UmsPointsHistory;
import com.ecommerce.entity.UmsUser;
import com.ecommerce.mapper.OmsOrderMapper;
import com.ecommerce.mapper.UmsUserMapper;
import com.ecommerce.service.UmsPointsHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class MessageConsumer {

    @Resource
    private OmsOrderMapper orderMapper;

    @Resource
    private UmsUserMapper userMapper;

    @Resource
    private UmsPointsHistoryService pointsHistoryService;

    @Async
    public void consumeSmsMessage(MessageProducer.SmsMessage message) {
        try {
            log.info("开始消费短信消息, phone: {}", message.getPhone());
            handleSmsSend(message);
            log.info("短信消息消费完成, phone: {}", message.getPhone());
        } catch (Exception e) {
            log.error("短信消息消费异常, phone: {}", message.getPhone(), e);
        }
    }

    @Async
    public void consumeOrderNotifyMessage(MessageProducer.OrderNotifyMessage message) {
        try {
            log.info("开始消费订单通知消息, orderId: {}", message.getOrderId());
            handleOrderNotify(message);
            log.info("订单通知消息消费完成, orderId: {}", message.getOrderId());
        } catch (Exception e) {
            log.error("订单通知消息消费异常, orderId: {}", message.getOrderId(), e);
        }
    }

    @Async
    public void consumePointsMessage(MessageProducer.PointsMessage message) {
        try {
            log.info("开始消费积分消息, userId: {}, points: {}", message.getUserId(), message.getPoints());
            handlePointsGrant(message);
            log.info("积分消息消费完成, userId: {}, points: {}", message.getUserId(), message.getPoints());
        } catch (Exception e) {
            log.error("积分消息消费异常, userId: {}, points: {}", message.getUserId(), message.getPoints(), e);
        }
    }

    @Async
    public void consumeLogisticsMessage(MessageProducer.LogisticsMessage message) {
        try {
            log.info("开始消费物流同步消息, orderId: {}", message.getOrderId());
            handleLogisticsSync(message);
            log.info("物流同步消息消费完成, orderId: {}", message.getOrderId());
        } catch (Exception e) {
            log.error("物流同步消息消费异常, orderId: {}", message.getOrderId(), e);
        }
    }

    private void handleSmsSend(MessageProducer.SmsMessage message) {
        log.info("发送短信验证码, phone: {}, code: {}", message.getPhone(), message.getCode());
    }

    private void handleOrderNotify(MessageProducer.OrderNotifyMessage message) {
        OmsOrder order = orderMapper.selectById(message.getOrderId());
        if (order != null) {
            log.info("发送订单通知, orderNo: {}, status: {}", order.getOrderNo(), order.getStatus());
        } else {
            log.warn("订单不存在, orderId: {}", message.getOrderId());
        }
    }

    private void handlePointsGrant(MessageProducer.PointsMessage message) {
        UmsUser user = userMapper.selectById(message.getUserId());
        if (user != null) {
            Integer currentBalance = user.getPoints() != null ? user.getPoints() : 0;
            Integer newBalance = currentBalance + message.getPoints();
            
            user.setPoints(newBalance);
            userMapper.updateById(user);

            UmsPointsHistory history = new UmsPointsHistory();
            history.setUserId(message.getUserId());
            history.setUserName(user.getNickname() != null ? user.getNickname() : user.getPhone());
            history.setPoints(message.getPoints());
            history.setType(1);
            history.setReason("订单完成奖励");
            history.setBalance(newBalance);
            pointsHistoryService.save(history);

            log.info("积分发放成功, userId: {}, nickname: {}, points: {}, balance: {}", 
                    message.getUserId(), user.getNickname(), message.getPoints(), newBalance);
        } else {
            log.warn("用户不存在, userId: {}", message.getUserId());
        }
    }

    private void handleLogisticsSync(MessageProducer.LogisticsMessage message) {
        OmsOrder order = orderMapper.selectById(message.getOrderId());
        if (order != null) {
            log.info("物流同步处理, orderNo: {}, receiverPhone: {}", order.getOrderNo(), order.getReceiverPhone());
        } else {
            log.warn("订单不存在, orderId: {}", message.getOrderId());
        }
    }
}
