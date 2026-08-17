package com.ecommerce.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class CacheServiceImpl implements CacheService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("Cache get error, key: {}", key, e);
            return null;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value == null) {
                return null;
            }
            return (T) value;
        } catch (Exception e) {
            log.warn("Cache get error, key: {}", key, e);
            return null;
        }
    }

    @Override
    public boolean set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            log.warn("Cache set error, key: {}", key, e);
            return false;
        }
    }

    @Override
    public boolean set(String key, Object value, long expire, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, expire, unit);
            return true;
        } catch (Exception e) {
            log.warn("Cache set with expire error, key: {}", key, e);
            return false;
        }
    }

    @Override
    public boolean setWithRandomExpire(String key, Object value, long baseExpire, long maxRandom, TimeUnit unit) {
        try {
            long random = ThreadLocalRandom.current().nextLong(0, maxRandom + 1);
            long expire = baseExpire + random;
            redisTemplate.opsForValue().set(key, value, expire, unit);
            return true;
        } catch (Exception e) {
            log.warn("Cache setWithRandomExpire error, key: {}", key, e);
            return false;
        }
    }

    @Override
    public boolean delete(String key) {
        try {
            redisTemplate.delete(key);
            return true;
        } catch (Exception e) {
            log.warn("Cache delete error, key: {}", key, e);
            return false;
        }
    }

    @Override
    public boolean delete(Collection<String> keys) {
        try {
            redisTemplate.delete(keys);
            return true;
        } catch (Exception e) {
            log.warn("Cache delete batch error", e);
            return false;
        }
    }

    @Override
    public boolean hasKey(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.warn("Cache hasKey error, key: {}", key, e);
            return false;
        }
    }

    @Override
    public boolean expire(String key, long time, TimeUnit unit) {
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(key, time, unit));
        } catch (Exception e) {
            log.warn("Cache expire error, key: {}", key, e);
            return false;
        }
    }

    @Override
    public long getExpire(String key) {
        try {
            Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            return expire != null ? expire : -1;
        } catch (Exception e) {
            log.warn("Cache getExpire error, key: {}", key, e);
            return -1;
        }
    }

    @Override
    public Set<String> keys(String pattern) {
        try {
            return redisTemplate.keys(pattern);
        } catch (Exception e) {
            log.warn("Cache keys error, pattern: {}", pattern, e);
            return null;
        }
    }

    @Override
    public Map<Object, Object> hGetAll(String key) {
        try {
            return redisTemplate.opsForHash().entries(key);
        } catch (Exception e) {
            log.warn("Cache hGetAll error, key: {}", key, e);
            return null;
        }
    }

    @Override
    public Object hGet(String key, String item) {
        try {
            return redisTemplate.opsForHash().get(key, item);
        } catch (Exception e) {
            log.warn("Cache hGet error, key: {}, item: {}", key, item, e);
            return null;
        }
    }

    @Override
    public boolean hSet(String key, String item, Object value) {
        try {
            redisTemplate.opsForHash().put(key, item, value);
            return true;
        } catch (Exception e) {
            log.warn("Cache hSet error, key: {}, item: {}", key, item, e);
            return false;
        }
    }

    @Override
    public boolean hSet(String key, String item, Object value, long time, TimeUnit unit) {
        try {
            redisTemplate.opsForHash().put(key, item, value);
            redisTemplate.expire(key, time, unit);
            return true;
        } catch (Exception e) {
            log.warn("Cache hSet with expire error, key: {}, item: {}", key, item, e);
            return false;
        }
    }

    @Override
    public long incr(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.warn("Cache incr error, key: {}", key, e);
            return 0;
        }
    }

    @Override
    public long decr(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().decrement(key, delta);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.warn("Cache decr error, key: {}", key, e);
            return 0;
        }
    }

    @Override
    public boolean setIfAbsent(String key, Object value, long expire, TimeUnit unit) {
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value, expire, unit));
        } catch (Exception e) {
            log.warn("Cache setIfAbsent error, key: {}", key, e);
            return false;
        }
    }
}
