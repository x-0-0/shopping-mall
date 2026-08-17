package com.ecommerce.limit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component("slidingWindowRateLimiter")
public class SlidingWindowRateLimiter implements RateLimiter {

    private static final String KEY_PREFIX = "rate:limit:sliding:";

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean tryAcquire(String key, int limit, int windowSeconds) {
        try {
            String zsetKey = KEY_PREFIX + key;
            long now = System.currentTimeMillis();
            long windowMillis = windowSeconds * 1000L;

            ZSetOperations<String, Object> zSetOps = redisTemplate.opsForZSet();

            zSetOps.removeRangeByScore(zsetKey, 0, now - windowMillis);

            Long currentCount = zSetOps.zCard(zsetKey);
            if (currentCount == null) {
                currentCount = 0L;
            }

            if (currentCount < limit) {
                String value = now + ":" + UUID.randomUUID();
                zSetOps.add(zsetKey, value, now);
                redisTemplate.expire(zsetKey, windowSeconds * 2L, TimeUnit.SECONDS);
                return true;
            }

            return false;
        } catch (Exception e) {
            log.warn("SlidingWindowRateLimiter tryAcquire error, key: {}", key, e);
            return true;
        }
    }

    @Override
    public void acquire(String key, int limit, int windowSeconds) throws InterruptedException {
        while (!tryAcquire(key, limit, windowSeconds)) {
            Thread.sleep(100);
        }
    }

    @Override
    public boolean tryAcquire(String key, int limit, long window, TimeUnit unit) {
        int windowSeconds = (int) unit.toSeconds(window);
        return tryAcquire(key, limit, windowSeconds);
    }

    @Override
    public void acquire(String key, int limit, long window, TimeUnit unit) throws InterruptedException {
        int windowSeconds = (int) unit.toSeconds(window);
        acquire(key, limit, windowSeconds);
    }
}
