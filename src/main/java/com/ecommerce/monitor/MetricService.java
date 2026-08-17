package com.ecommerce.monitor;

import com.ecommerce.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class MetricService {

    @Resource
    private RedisUtil redisUtil;

    private static final String METRIC_PREFIX = "mall:metric:";

    public void recordRequest(String endpoint, long duration, boolean success) {
        String today = LocalDate.now().toString();

        String requestKey = METRIC_PREFIX + "request:" + endpoint + ":" + today;
        redisUtil.incr(requestKey, 1);

        String latencyKey = METRIC_PREFIX + "latency:" + endpoint + ":" + today;
        redisUtil.zAdd(latencyKey, String.valueOf(System.currentTimeMillis()), duration);

        if (success) {
            String successKey = METRIC_PREFIX + "success:" + endpoint + ":" + today;
            redisUtil.incr(successKey, 1);
        } else {
            String errorKey = METRIC_PREFIX + "error:" + endpoint + ":" + today;
            redisUtil.incr(errorKey, 1);
        }

        redisUtil.expire(requestKey, 7, TimeUnit.DAYS);
        redisUtil.expire(latencyKey, 7, TimeUnit.DAYS);
        redisUtil.expire(METRIC_PREFIX + "success:" + endpoint + ":" + today, 7, TimeUnit.DAYS);
        redisUtil.expire(METRIC_PREFIX + "error:" + endpoint + ":" + today, 7, TimeUnit.DAYS);
    }

    public void recordOrderCreated(Long userId, BigDecimal amount) {
        String today = LocalDate.now().toString();

        String orderKey = METRIC_PREFIX + "order:count:" + today;
        redisUtil.incr(orderKey, 1);

        String amountKey = METRIC_PREFIX + "order:amount:" + today;
        redisUtil.hincr(amountKey, "total", amount.doubleValue());

        redisUtil.expire(orderKey, 30, TimeUnit.DAYS);
        redisUtil.expire(amountKey, 30, TimeUnit.DAYS);
    }

    public void recordUserRegistered() {
        String today = LocalDate.now().toString();
        String key = METRIC_PREFIX + "user:register:" + today;
        redisUtil.incr(key, 1);
        redisUtil.expire(key, 30, TimeUnit.DAYS);
    }

    public void recordPaymentSuccess(BigDecimal amount) {
        String today = LocalDate.now().toString();
        String key = METRIC_PREFIX + "payment:amount:" + today;
        redisUtil.hincr(key, "total", amount.doubleValue());
        redisUtil.expire(key, 30, TimeUnit.DAYS);
    }

    public Map<String, Object> getDailyMetrics(String date) {
        Map<String, Object> metrics = new HashMap<>();

        String orderCount = String.valueOf(redisUtil.get(METRIC_PREFIX + "order:count:" + date));
        String orderAmount = String.valueOf(redisUtil.hget(METRIC_PREFIX + "order:amount:" + date, "total"));
        String userRegister = String.valueOf(redisUtil.get(METRIC_PREFIX + "user:register:" + date));
        String paymentAmount = String.valueOf(redisUtil.hget(METRIC_PREFIX + "payment:amount:" + date, "total"));

        metrics.put("orderCount", "null".equals(orderCount) ? 0 : Long.parseLong(orderCount));
        metrics.put("orderAmount", "null".equals(orderAmount) ? 0 : Double.parseDouble(orderAmount));
        metrics.put("userRegister", "null".equals(userRegister) ? 0 : Long.parseLong(userRegister));
        metrics.put("paymentAmount", "null".equals(paymentAmount) ? 0 : Double.parseDouble(paymentAmount));

        return metrics;
    }

    public Map<String, Object> getRealtimeMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        String today = LocalDate.now().toString();

        metrics.put("today", today);
        metrics.put("daily", getDailyMetrics(today));

        return metrics;
    }
}