package com.ecommerce.monitor;

import com.ecommerce.utils.RedisUtil;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Component
public class CustomHealthIndicator implements HealthIndicator {

    @Resource
    private RedisUtil redisUtil;

    @Override
    public Health health() {
        try {
            String testKey = "health_check:" + System.currentTimeMillis();
            redisUtil.set(testKey, "1", 10, TimeUnit.SECONDS);
            String value = (String) redisUtil.get(testKey);
            if ("1".equals(value)) {
                return Health.up()
                        .withDetail("redis", "正常")
                        .withDetail("time", LocalDateTime.now().toString())
                        .build();
            } else {
                return Health.down()
                        .withDetail("redis", "异常")
                        .build();
            }
        } catch (Exception e) {
            return Health.down(e)
                    .withDetail("redis", "连接失败")
                    .build();
        }
    }
}