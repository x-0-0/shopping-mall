package com.ecommerce.lock;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RedissonDistributedLock implements DistributedLock {

    @Resource
    private RedissonClient redissonClient;

    @Value("${mall.redis.prefix.lock:mall:lock:}")
    private String lockPrefix;

    private final ConcurrentHashMap<String, RLock> lockMap = new ConcurrentHashMap<>();

    @Override
    public boolean tryLock(String key, long waitTime, long leaseTime, TimeUnit unit) {
        try {
            String lockKey = buildLockKey(key);
            RLock lock = redissonClient.getLock(lockKey);
            lockMap.put(key, lock);
            return lock.tryLock(waitTime, leaseTime, unit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("DistributedLock tryLock interrupted, key: {}", key, e);
            return false;
        } catch (Exception e) {
            log.warn("DistributedLock tryLock error, key: {}", key, e);
            return false;
        }
    }

    @Override
    public void unlock(String key) {
        try {
            RLock lock = lockMap.get(key);
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
                lockMap.remove(key);
            }
        } catch (Exception e) {
            log.warn("DistributedLock unlock error, key: {}", key, e);
        }
    }

    @Override
    public boolean isHeldByCurrentThread(String key) {
        try {
            RLock lock = lockMap.get(key);
            if (lock == null) {
                String lockKey = buildLockKey(key);
                lock = redissonClient.getLock(lockKey);
            }
            return lock.isHeldByCurrentThread();
        } catch (Exception e) {
            log.warn("DistributedLock isHeldByCurrentThread error, key: {}", key, e);
            return false;
        }
    }

    private String buildLockKey(String key) {
        return lockPrefix + key;
    }
}
