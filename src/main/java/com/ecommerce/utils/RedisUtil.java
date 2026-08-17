package com.ecommerce.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.*;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {

    private static final Logger log = LoggerFactory.getLogger(RedisUtil.class);

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public boolean set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            log.warn("Redis set error, key: {}", key, e);
            return false;
        }
    }

    public boolean set(String key, Object value, long time, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, time, unit);
            return true;
        } catch (Exception e) {
            log.warn("Redis set with expire error, key: {}", key, e);
            return false;
        }
    }

    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("Redis get error, key: {}", key, e);
            return null;
        }
    }

    public boolean del(String... key) {
        try {
            if (key != null && key.length > 0) {
                if (key.length == 1) {
                    redisTemplate.delete(key[0]);
                } else {
                    redisTemplate.delete(java.util.Arrays.asList(key));
                }
            }
            return true;
        } catch (Exception e) {
            log.warn("Redis del error, keys: {}", key, e);
            return false;
        }
    }

    public boolean del(Collection<String> keys) {
        try {
            redisTemplate.delete(keys);
            return true;
        } catch (Exception e) {
            log.warn("Redis del error, keys: {}", keys, e);
            return false;
        }
    }

    public boolean expire(String key, long time, TimeUnit unit) {
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(key, time, unit));
        } catch (Exception e) {
            log.warn("Redis expire error, key: {}", key, e);
            return false;
        }
    }

    public long getExpire(String key) {
        try {
            Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            return expire != null ? expire : -1;
        } catch (Exception e) {
            log.warn("Redis getExpire error, key: {}", key, e);
            return -1;
        }
    }

    public boolean hasKey(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.warn("Redis hasKey error, key: {}", key, e);
            return false;
        }
    }

    public long incr(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.warn("Redis incr error, key: {}", key, e);
            return 0;
        }
    }

    public long decr(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().decrement(key, delta);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.warn("Redis decr error, key: {}", key, e);
            return 0;
        }
    }

    public Object hget(String key, String item) {
        try {
            return redisTemplate.opsForHash().get(key, item);
        } catch (Exception e) {
            log.warn("Redis hget error, key: {}, item: {}", key, item, e);
            return null;
        }
    }

    public Map<Object, Object> hmget(String key) {
        try {
            return redisTemplate.opsForHash().entries(key);
        } catch (Exception e) {
            log.warn("Redis hmget error, key: {}", key, e);
            return null;
        }
    }

    public boolean hmset(String key, Map<String, Object> map) {
        try {
            redisTemplate.opsForHash().putAll(key, map);
            return true;
        } catch (Exception e) {
            log.warn("Redis hmset error, key: {}", key, e);
            return false;
        }
    }

    public boolean hmset(String key, Map<String, Object> map, long time, TimeUnit unit) {
        try {
            redisTemplate.opsForHash().putAll(key, map);
            expire(key, time, unit);
            return true;
        } catch (Exception e) {
            log.warn("Redis hmset with expire error, key: {}", key, e);
            return false;
        }
    }

    public boolean hset(String key, String item, Object value) {
        try {
            redisTemplate.opsForHash().put(key, item, value);
            return true;
        } catch (Exception e) {
            log.warn("Redis hset error, key: {}, item: {}", key, item, e);
            return false;
        }
    }

    public boolean hset(String key, String item, Object value, long time, TimeUnit unit) {
        try {
            redisTemplate.opsForHash().put(key, item, value);
            expire(key, time, unit);
            return true;
        } catch (Exception e) {
            log.warn("Redis hset with expire error, key: {}, item: {}", key, item, e);
            return false;
        }
    }

    public boolean hdel(String key, Object... item) {
        try {
            redisTemplate.opsForHash().delete(key, item);
            return true;
        } catch (Exception e) {
            log.warn("Redis hdel error, key: {}, items: {}", key, item, e);
            return false;
        }
    }

    public boolean hHasKey(String key, String item) {
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForHash().hasKey(key, item));
        } catch (Exception e) {
            log.warn("Redis hHasKey error, key: {}, item: {}", key, item, e);
            return false;
        }
    }

    public Set<Object> hkeys(String key) {
        try {
            return redisTemplate.opsForHash().keys(key);
        } catch (Exception e) {
            log.warn("Redis hkeys error, key: {}", key, e);
            return null;
        }
    }

    public double hincr(String key, String item, double by) {
        try {
            return redisTemplate.opsForHash().increment(key, item, by);
        } catch (Exception e) {
            log.warn("Redis hincr error, key: {}, item: {}", key, item, e);
            return 0;
        }
    }

    public double hdecr(String key, String item, double by) {
        try {
            return redisTemplate.opsForHash().increment(key, item, -by);
        } catch (Exception e) {
            log.warn("Redis hdecr error, key: {}, item: {}", key, item, e);
            return 0;
        }
    }

    public Set<Object> sGet(String key) {
        try {
            return redisTemplate.opsForSet().members(key);
        } catch (Exception e) {
            log.warn("Redis sGet error, key: {}", key, e);
            return null;
        }
    }

    public boolean sIsMember(String key, Object value) {
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, value));
        } catch (Exception e) {
            log.warn("Redis sismember error, key: {}, value: {}", key, value, e);
            return false;
        }
    }

    public boolean sIsMember(String key, Object... values) {
        try {
            return redisTemplate.opsForSet().isMember(key, values).entrySet().stream()
                    .allMatch(Map.Entry::getValue);
        } catch (Exception e) {
            log.warn("Redis sismember error, key: {}", key, e);
            return false;
        }
    }

    public long sCard(String key) {
        try {
            Long size = redisTemplate.opsForSet().size(key);
            return size != null ? size : 0;
        } catch (Exception e) {
            log.warn("Redis scard error, key: {}", key, e);
            return 0;
        }
    }

    public long sAdd(String key, Object... values) {
        try {
            Long count = redisTemplate.opsForSet().add(key, values);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.warn("Redis sadd error, key: {}, values: {}", key, values, e);
            return 0;
        }
    }

    public long sAdd(String key, long time, TimeUnit unit, Object... values) {
        try {
            Long count = redisTemplate.opsForSet().add(key, values);
            expire(key, time, unit);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.warn("Redis sadd with expire error, key: {}", key, e);
            return 0;
        }
    }

    public long sRem(String key, Object... values) {
        try {
            Long count = redisTemplate.opsForSet().remove(key, values);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.warn("Redis srem error, key: {}, values: {}", key, values, e);
            return 0;
        }
    }

    public boolean zAdd(String key, Object value, double score) {
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForZSet().add(key, value, score));
        } catch (Exception e) {
            log.warn("Redis zadd error, key: {}, value: {}", key, value, e);
            return false;
        }
    }

    public double zIncrBy(String key, Object value, double delta) {
        try {
            Double score = redisTemplate.opsForZSet().incrementScore(key, value, delta);
            return score != null ? score : 0;
        } catch (Exception e) {
            log.warn("Redis zincrby error, key: {}, value: {}", key, value, e);
            return 0;
        }
    }

    public Set<Object> zRange(String key, long start, long end) {
        try {
            return redisTemplate.opsForZSet().range(key, start, end);
        } catch (Exception e) {
            log.warn("Redis zrange error, key: {}", key, e);
            return null;
        }
    }

    public Set<Object> zRevRange(String key, long start, long end) {
        try {
            return redisTemplate.opsForZSet().reverseRange(key, start, end);
        } catch (Exception e) {
            log.warn("Redis zrevrange error, key: {}", key, e);
            return null;
        }
    }

    public Long zRank(String key, Object value) {
        try {
            return redisTemplate.opsForZSet().rank(key, value);
        } catch (Exception e) {
            log.warn("Redis zrank error, key: {}, value: {}", key, value, e);
            return null;
        }
    }

    public Set<ZSetOperations.TypedTuple<Object>> zRangeByScoreWithScores(String key, double min, double max) {
        try {
            return redisTemplate.opsForZSet().rangeByScoreWithScores(key, min, max);
        } catch (Exception e) {
            log.warn("Redis zRangeByScoreWithScores error, key: {}", key, e);
            return null;
        }
    }

    public long zRemove(String key, Object... values) {
        try {
            Long count = redisTemplate.opsForZSet().remove(key, values);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.warn("Redis zRemove error, key: {}", key, e);
            return 0;
        }
    }

    public long lPush(String key, Object value) {
        try {
            Long index = redisTemplate.opsForList().leftPush(key, value);
            return index != null ? index : -1;
        } catch (Exception e) {
            log.warn("Redis lpush error, key: {}", key, e);
            return -1;
        }
    }

    public long lPushAll(String key, List<Object> values) {
        try {
            Long index = redisTemplate.opsForList().leftPushAll(key, values);
            return index != null ? index : -1;
        } catch (Exception e) {
            log.warn("Redis lpushAll error, key: {}", key, e);
            return -1;
        }
    }

    public long rPush(String key, Object value) {
        try {
            Long index = redisTemplate.opsForList().rightPush(key, value);
            return index != null ? index : -1;
        } catch (Exception e) {
            log.warn("Redis rpush error, key: {}", key, e);
            return -1;
        }
    }

    public long rPushAll(String key, List<Object> values) {
        try {
            Long index = redisTemplate.opsForList().rightPushAll(key, values);
            return index != null ? index : -1;
        } catch (Exception e) {
            log.warn("Redis rpushAll error, key: {}", key, e);
            return -1;
        }
    }

    public Object lPop(String key) {
        try {
            return redisTemplate.opsForList().leftPop(key);
        } catch (Exception e) {
            log.warn("Redis lpop error, key: {}", key, e);
            return null;
        }
    }

    public Object rPop(String key) {
        try {
            return redisTemplate.opsForList().rightPop(key);
        } catch (Exception e) {
            log.warn("Redis rpop error, key: {}", key, e);
            return null;
        }
    }

    public List<Object> lRange(String key, long start, long end) {
        try {
            return redisTemplate.opsForList().range(key, start, end);
        } catch (Exception e) {
            log.warn("Redis lrange error, key: {}", key, e);
            return null;
        }
    }

    public long lSize(String key) {
        try {
            Long size = redisTemplate.opsForList().size(key);
            return size != null ? size : 0;
        } catch (Exception e) {
            log.warn("Redis lSize error, key: {}", key, e);
            return 0;
        }
    }

    public boolean lSet(String key, long index, Object value) {
        try {
            redisTemplate.opsForList().set(key, index, value);
            return true;
        } catch (Exception e) {
            log.warn("Redis lset error, key: {}, index: {}", key, index, e);
            return false;
        }
    }

    public long lRemove(String key, long count, Object value) {
        try {
            Long remove = redisTemplate.opsForList().remove(key, count, value);
            return remove != null ? remove : 0;
        } catch (Exception e) {
            log.warn("Redis lRemove error, key: {}", key, e);
            return 0;
        }
    }
}
