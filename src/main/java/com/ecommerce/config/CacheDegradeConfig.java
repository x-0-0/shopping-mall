package com.ecommerce.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
public class CacheDegradeConfig {

    private static final String DEGRADE_KEY = "mall:cache:degrade";

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${mall.cache.degrade-enabled:false}")
    private boolean degradeEnabled;

    private final AtomicBoolean localDegradeFlag = new AtomicBoolean(false);

    private volatile long lastCheckTime = 0;
    private static final long CHECK_INTERVAL = 10000L;

    public boolean isDegradeEnabled() {
        if (degradeEnabled) {
            return true;
        }

        if (localDegradeFlag.get()) {
            long now = System.currentTimeMillis();
            if (now - lastCheckTime > CHECK_INTERVAL) {
                lastCheckTime = now;
                checkRedisConnection();
            }
            return true;
        }

        return false;
    }

    public void enableDegrade() {
        try {
            redisTemplate.opsForValue().set(DEGRADE_KEY, "true");
            localDegradeFlag.set(true);
            log.info("缓存降级已开启");
        } catch (Exception e) {
            log.warn("设置缓存降级开关失败", e);
        }
    }

    public void disableDegrade() {
        try {
            redisTemplate.delete(DEGRADE_KEY);
            localDegradeFlag.set(false);
            log.info("缓存降级已关闭");
        } catch (Exception e) {
            log.warn("关闭缓存降级开关失败", e);
        }
    }

    public boolean checkRedisConnection() {
        try {
            redisTemplate.hasKey("ping");
            localDegradeFlag.set(false);
            return true;
        } catch (Exception e) {
            log.warn("Redis连接异常，开启缓存降级", e);
            localDegradeFlag.set(true);
            return false;
        }
    }

    public boolean getLocalDegradeFlag() {
        return localDegradeFlag.get();
    }
}
