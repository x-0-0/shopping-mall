package com.ecommerce.limit;

import java.util.concurrent.TimeUnit;

public interface RateLimiter {

    boolean tryAcquire(String key, int limit, int windowSeconds);

    void acquire(String key, int limit, int windowSeconds) throws InterruptedException;

    boolean tryAcquire(String key, int limit, long window, TimeUnit unit);

    void acquire(String key, int limit, long window, TimeUnit unit) throws InterruptedException;
}
