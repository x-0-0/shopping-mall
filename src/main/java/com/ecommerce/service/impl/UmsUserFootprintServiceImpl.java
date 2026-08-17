package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.PmsProductSku;
import com.ecommerce.entity.PmsProductSpu;
import com.ecommerce.entity.UmsUserFootprint;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.PmsProductSkuMapper;
import com.ecommerce.mapper.PmsProductSpuMapper;
import com.ecommerce.mapper.UmsUserFootprintMapper;
import com.ecommerce.service.UmsUserFootprintService;
import com.ecommerce.context.UserContext;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.FootprintVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UmsUserFootprintServiceImpl extends ServiceImpl<UmsUserFootprintMapper, UmsUserFootprint> implements UmsUserFootprintService {

    private static final String FOOTPRINT_PREFIX = "user:footprint:";

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private PmsProductSpuMapper productSpuMapper;

    @Resource
    private PmsProductSkuMapper productSkuMapper;

    @Override
    public PageResult<FootprintVO> list(Integer pageNum, Integer pageSize) {
        Long userId = UserContext.getUserId();
        Page<UmsUserFootprint> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UmsUserFootprint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserFootprint::getUserId, userId)
                .orderByDesc(UmsUserFootprint::getCreateTime);
        page(page, wrapper);

        List<UmsUserFootprint> records = page.getRecords();
        List<Long> productIds = records.stream().map(UmsUserFootprint::getProductId).collect(Collectors.toList());
        
        Map<Long, PmsProductSpu> productMap = productIds.isEmpty() ? Map.of() : productSpuMapper.selectBatchIds(productIds)
                .stream()
                .collect(Collectors.toMap(PmsProductSpu::getId, p -> p));

        LambdaQueryWrapper<PmsProductSku> skuWrapper = new LambdaQueryWrapper<>();
        skuWrapper.in(PmsProductSku::getSpuId, productIds);
        Map<Long, BigDecimal> priceMap = productIds.isEmpty() ? Map.of() : productSkuMapper.selectList(skuWrapper)
                .stream()
                .collect(Collectors.toMap(PmsProductSku::getSpuId, PmsProductSku::getPrice, (a, b) -> a.compareTo(b) < 0 ? a : b));

        List<FootprintVO> list = records.stream().map(footprint -> {
            FootprintVO vo = new FootprintVO();
            vo.setId(footprint.getId());
            vo.setUserId(footprint.getUserId());
            vo.setProductId(footprint.getProductId());
            vo.setCreateTime(footprint.getCreateTime());

            PmsProductSpu product = productMap.get(footprint.getProductId());
            if (product != null) {
                vo.setProductName(product.getName());
                vo.setProductPic(product.getMainImage());
                vo.setProductPrice(priceMap.getOrDefault(product.getId(), BigDecimal.ZERO));
            }
            return vo;
        }).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    @Override
    public void addFootprint(Long productId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return;
        }
        String key = FOOTPRINT_PREFIX + userId;
        LambdaQueryWrapper<UmsUserFootprint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserFootprint::getUserId, userId)
                .eq(UmsUserFootprint::getProductId, productId);
        UmsUserFootprint exist = getOne(wrapper);
        if (exist != null) {
            removeById(exist.getId());
        }
        UmsUserFootprint footprint = new UmsUserFootprint();
        footprint.setUserId(userId);
        footprint.setProductId(productId);
        save(footprint);
        redisUtil.zAdd(key, productId, System.currentTimeMillis());
    }

    @Override
    public void delete(Long id) {
        Long userId = UserContext.getUserId();
        UmsUserFootprint footprint = getById(id);
        if (footprint == null || !footprint.getUserId().equals(userId)) {
            throw new BusinessException("足迹不存在");
        }
        String key = FOOTPRINT_PREFIX + userId;
        redisUtil.zRemove(key, footprint.getProductId());
        removeById(id);
    }

    @Override
    public void clear() {
        Long userId = UserContext.getUserId();
        String key = FOOTPRINT_PREFIX + userId;
        LambdaQueryWrapper<UmsUserFootprint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserFootprint::getUserId, userId);
        remove(wrapper);
        redisUtil.del(key);
    }
}
