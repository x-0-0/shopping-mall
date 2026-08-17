package com.ecommerce.utils;

import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

@Component
public class BloomFilterHelper {

    private static final Logger log = LoggerFactory.getLogger(BloomFilterHelper.class);

    @Resource
    private RedissonClient redissonClient;

    @Value("${mall.redis.prefix.bloom-filter:mall:bloom:product}")
    private String bloomFilterKey;

    private RBloomFilter<Long> bloomFilter;

    @PostConstruct
    public void init() {
        try {
            bloomFilter = redissonClient.getBloomFilter(bloomFilterKey);
            bloomFilter.tryInit(1000000L, 0.01);
        } catch (Exception e) {
            log.warn("BloomFilter init error", e);
        }
    }

    public boolean mightContain(Long productId) {
        try {
            if (bloomFilter == null) {
                return true;
            }
            return bloomFilter.contains(productId);
        } catch (Exception e) {
            log.warn("BloomFilter mightContain error, productId: {}", productId, e);
            return true;
        }
    }

    public boolean add(Long productId) {
        try {
            if (bloomFilter == null) {
                return false;
            }
            return bloomFilter.add(productId);
        } catch (Exception e) {
            log.warn("BloomFilter add error, productId: {}", productId, e);
            return false;
        }
    }

    public boolean addAll(Iterable<Long> productIds) {
        try {
            if (bloomFilter == null) {
                return false;
            }
            for (Long productId : productIds) {
                bloomFilter.add(productId);
            }
            return true;
        } catch (Exception e) {
            log.warn("BloomFilter addAll error", e);
            return false;
        }
    }
}
