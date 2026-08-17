package com.ecommerce.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RedisMessageQueue {

    private static final String QUEUE_PREFIX = "mall:mq:";

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    public boolean send(String queue, Object message) {
        try {
            String queueKey = buildQueueKey(queue);
            redisTemplate.opsForList().rightPush(queueKey, message);
            return true;
        } catch (Exception e) {
            log.warn("RedisMessageQueue send error, queue: {}", queue, e);
            return false;
        }
    }

    public Object receive(String queue) {
        try {
            String queueKey = buildQueueKey(queue);
            return redisTemplate.opsForList().leftPop(queueKey);
        } catch (Exception e) {
            log.warn("RedisMessageQueue receive error, queue: {}", queue, e);
            return null;
        }
    }

    public Object receive(String queue, long timeout, TimeUnit unit) {
        try {
            String queueKey = buildQueueKey(queue);
            return redisTemplate.opsForList().leftPop(queueKey, timeout, unit);
        } catch (Exception e) {
            log.warn("RedisMessageQueue receive with timeout error, queue: {}", queue, e);
            return null;
        }
    }

    public List<Object> batchReceive(String queue, int count) {
        try {
            String queueKey = buildQueueKey(queue);
            List<Object> messages = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                Object message = redisTemplate.opsForList().leftPop(queueKey);
                if (message == null) {
                    break;
                }
                messages.add(message);
            }
            return messages;
        } catch (Exception e) {
            log.warn("RedisMessageQueue batchReceive error, queue: {}, count: {}", queue, count, e);
            return new ArrayList<>();
        }
    }

    public long size(String queue) {
        try {
            String queueKey = buildQueueKey(queue);
            Long size = redisTemplate.opsForList().size(queueKey);
            return size != null ? size : 0;
        } catch (Exception e) {
            log.warn("RedisMessageQueue size error, queue: {}", queue, e);
            return 0;
        }
    }

    private String buildQueueKey(String queue) {
        return QUEUE_PREFIX + queue;
    }
}
