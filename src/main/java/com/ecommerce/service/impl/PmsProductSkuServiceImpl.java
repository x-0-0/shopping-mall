package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ecommerce.entity.PmsProductSku;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.PmsProductSkuMapper;
import com.ecommerce.service.PmsProductSkuService;
import com.ecommerce.vo.SkuVO;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class PmsProductSkuServiceImpl implements PmsProductSkuService {

    @Autowired
    private PmsProductSkuMapper skuMapper;

    @Autowired
    private RedissonClient redissonClient;

    @Value("${mall.redis.prefix.lock:mall:lock:}")
    private String lockPrefix;

    @Override
    public SkuVO getById(Long id) {
        PmsProductSku sku = skuMapper.selectById(id);
        if (sku == null) {
            return null;
        }
        SkuVO vo = new SkuVO();
        BeanUtil.copyProperties(sku, vo);
        return vo;
    }

    @Override
    public List<SkuVO> listBySpuId(Long spuId) {
        List<PmsProductSku> skuList = skuMapper.selectBySpuId(spuId);
        return skuList.stream().map(sku -> {
            SkuVO vo = new SkuVO();
            BeanUtil.copyProperties(sku, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void updateStock(Long skuId, Integer quantity) {
        if (quantity == null) {
            throw new BusinessException("库存数量不能为空");
        }
        skuMapper.updateStock(skuId, quantity);
    }

    @Override
    public boolean deductStock(Long skuId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("扣减数量必须大于0");
        }
        String lockKey = lockPrefix + "sku:stock:" + skuId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock(10, TimeUnit.SECONDS);
            int rows = skuMapper.decreaseStock(skuId, quantity);
            return rows > 0;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public boolean lockStock(Long skuId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("锁定数量必须大于0");
        }
        String lockKey = lockPrefix + "sku:stock:" + skuId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock(10, TimeUnit.SECONDS);
            int rows = skuMapper.lockStock(skuId, quantity);
            return rows > 0;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public boolean unlockStock(Long skuId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("解锁数量必须大于0");
        }
        String lockKey = lockPrefix + "sku:stock:" + skuId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock(10, TimeUnit.SECONDS);
            int rows = skuMapper.unlockStock(skuId, quantity);
            return rows > 0;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public boolean confirmDeduction(Long skuId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("扣减数量必须大于0");
        }
        String lockKey = lockPrefix + "sku:stock:" + skuId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock(10, TimeUnit.SECONDS);
            int rows = skuMapper.confirmDeduction(skuId, quantity);
            return rows > 0;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
