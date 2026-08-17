package com.ecommerce.cache;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public interface CacheService {

    Object get(String key);

    <T> T get(String key, Class<T> clazz);

    boolean set(String key, Object value);

    boolean set(String key, Object value, long expire, TimeUnit unit);

    boolean setWithRandomExpire(String key, Object value, long baseExpire, long maxRandom, TimeUnit unit);

    boolean delete(String key);

    boolean delete(Collection<String> keys);

    boolean hasKey(String key);

    boolean expire(String key, long time, TimeUnit unit);

    long getExpire(String key);

    Set<String> keys(String pattern);

    Map<Object, Object> hGetAll(String key);

    Object hGet(String key, String item);

    boolean hSet(String key, String item, Object value);

    boolean hSet(String key, String item, Object value, long time, TimeUnit unit);

    long incr(String key, long delta);

    long decr(String key, long delta);

    boolean setIfAbsent(String key, Object value, long expire, TimeUnit unit);
}
