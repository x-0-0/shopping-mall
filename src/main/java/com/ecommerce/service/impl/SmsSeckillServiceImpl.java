package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.context.UserContext;
import com.ecommerce.dto.SeckillActivityAddDTO;
import com.ecommerce.dto.SeckillSkuAddDTO;
import com.ecommerce.entity.PmsProductSku;
import com.ecommerce.entity.PmsProductSpu;
import com.ecommerce.entity.SmsSeckillActivity;
import com.ecommerce.entity.SmsSeckillSku;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.PmsProductSkuMapper;
import com.ecommerce.mapper.PmsProductSpuMapper;
import com.ecommerce.mapper.SmsSeckillActivityMapper;
import com.ecommerce.mapper.SmsSeckillSkuMapper;
import com.ecommerce.service.SmsSeckillService;
import com.ecommerce.limit.RateLimiter;
import com.ecommerce.utils.BloomFilterHelper;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.utils.SnowFlakeUtil;
import com.ecommerce.vo.SeckillActivityVO;
import com.ecommerce.vo.SeckillSkuVO;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class SmsSeckillServiceImpl extends ServiceImpl<SmsSeckillActivityMapper, SmsSeckillActivity> implements SmsSeckillService {

    private static final String SECKILL_STOCK_PREFIX = "seckill:stock:";
    private static final String SECKILL_SKU_PREFIX = "seckill:sku:";
    private static final String SECKILL_USER_PREFIX = "seckill:user:";
    private static final String SECKILL_ORDER_PREFIX = "seckill:order:";
    private static final String SECKILL_RESULT_PREFIX = "seckill:result:";
    private static final String SECKILL_LOCK_PREFIX = "seckill:lock:";
    private static final String SECKILL_BLOOM_KEY = "seckill:bloom";
    private static final int SECKILL_RATE_LIMIT_COUNT = 10;
    private static final long SECKILL_RATE_LIMIT_WINDOW = 1;
    private static final long SECKILL_LOCK_WAIT_TIME = 3;
    private static final long SECKILL_LOCK_LEASE_TIME = 10;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private RedissonClient redissonClient;

    @Resource(name = "slidingWindowRateLimiter")
    private RateLimiter rateLimiter;

    @Resource
    private BloomFilterHelper bloomFilterHelper;

    @Resource
    private SmsSeckillSkuMapper seckillSkuMapper;

    @Resource
    private PmsProductSpuMapper productSpuMapper;

    @Resource
    private PmsProductSkuMapper productSkuMapper;

    @Resource
    private SnowFlakeUtil snowFlakeUtil;

    @Override
    public PageResult<SeckillActivityVO> listActivities(Integer pageNum, Integer pageSize, String name, Integer status) {
        Page<SmsSeckillActivity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SmsSeckillActivity> wrapper = new LambdaQueryWrapper<>();
        
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(SmsSeckillActivity::getName, name.trim());
        }
        
        if (status != null) {
            wrapper.eq(SmsSeckillActivity::getStatus, status);
        }
        
        wrapper.orderByDesc(SmsSeckillActivity::getSort, SmsSeckillActivity::getCreateTime);
        page = page(page, wrapper);

        List<SeckillActivityVO> voList = page.getRecords().stream().map(activity -> {
            SeckillActivityVO vo = new SeckillActivityVO();
            BeanUtils.copyProperties(activity, vo);
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(voList, page.getTotal(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addActivity(SeckillActivityAddDTO dto) {
        SmsSeckillActivity activity = new SmsSeckillActivity();
        BeanUtils.copyProperties(dto, activity);
        save(activity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateActivity(SeckillActivityAddDTO dto) {
        SmsSeckillActivity activity = getById(dto.getId());
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        BeanUtils.copyProperties(dto, activity);
        updateById(activity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteActivity(Long id) {
        SmsSeckillActivity activity = getById(id);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        removeById(id);

        LambdaQueryWrapper<SmsSeckillSku> skuWrapper = new LambdaQueryWrapper<>();
        skuWrapper.eq(SmsSeckillSku::getActivityId, id);
        List<SmsSeckillSku> skuList = seckillSkuMapper.selectList(skuWrapper);
        for (SmsSeckillSku sku : skuList) {
            redisUtil.del(SECKILL_STOCK_PREFIX + sku.getId());
            redisUtil.del(SECKILL_SKU_PREFIX + sku.getId());
            redisUtil.del(SECKILL_USER_PREFIX + sku.getId());
        }
        seckillSkuMapper.delete(skuWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSeckillSku(SeckillSkuAddDTO dto) {
        SmsSeckillActivity activity = getById(dto.getActivityId());
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        PmsProductSku productSku = productSkuMapper.selectById(dto.getSkuId());
        if (productSku == null) {
            throw new BusinessException("商品SKU不存在");
        }

        SmsSeckillSku sku = new SmsSeckillSku();
        BeanUtils.copyProperties(dto, sku);
        sku.setSpuId(productSku.getSpuId());
        sku.setSkuName(productSku.getSkuName());
        sku.setSkuPic(productSku.getImage());
        
        if (dto.getOriginalPrice() == null) {
            sku.setOriginalPrice(productSku.getPrice());
        }
        
        sku.setOriginalStock(dto.getStock());
        sku.setSoldCount(0);
        seckillSkuMapper.insert(sku);

        bloomFilterHelper.add(sku.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSeckillStock(Long seckillSkuId, Integer stock) {
        SmsSeckillSku sku = seckillSkuMapper.selectById(seckillSkuId);
        if (sku == null) {
            throw new BusinessException("秒杀商品不存在");
        }
        sku.setStock(stock);
        seckillSkuMapper.updateById(sku);

        String stockKey = SECKILL_STOCK_PREFIX + seckillSkuId;
        if (redisUtil.hasKey(stockKey)) {
            redisUtil.set(stockKey, stock);
        }
    }

    @Override
    public List<SeckillActivityVO> listCurrentActivities() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<SmsSeckillActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsSeckillActivity::getStatus, 1)
                .le(SmsSeckillActivity::getStartTime, now)
                .ge(SmsSeckillActivity::getEndTime, now)
                .orderByAsc(SmsSeckillActivity::getSort, SmsSeckillActivity::getStartTime);
        List<SmsSeckillActivity> activityList = list(wrapper);

        List<SeckillActivityVO> voList = new ArrayList<>();
        for (SmsSeckillActivity activity : activityList) {
            SeckillActivityVO vo = new SeckillActivityVO();
            BeanUtils.copyProperties(activity, vo);
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public List<SeckillSkuVO> getSeckillSkus(Long activityId) {
        String skuListKey = SECKILL_SKU_PREFIX + "list:" + activityId;
        List<Object> skuCacheList = redisUtil.lRange(skuListKey, 0, -1);
        if (skuCacheList != null && !skuCacheList.isEmpty()) {
            List<SeckillSkuVO> result = new ArrayList<>();
            for (Object obj : skuCacheList) {
                if (obj instanceof SeckillSkuVO) {
                    result.add((SeckillSkuVO) obj);
                }
            }
            if (!result.isEmpty()) {
                return result;
            }
        }

        LambdaQueryWrapper<SmsSeckillSku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsSeckillSku::getActivityId, activityId)
                .orderByAsc(SmsSeckillSku::getSort);
        List<SmsSeckillSku> skuList = seckillSkuMapper.selectList(wrapper);

        List<SeckillSkuVO> voList = new ArrayList<>();
        for (SmsSeckillSku sku : skuList) {
            SeckillSkuVO vo = convertToSkuVO(sku);
            voList.add(vo);
            redisUtil.lPush(skuListKey, vo);
        }

        return voList;
    }

    @Override
    public SeckillSkuVO getSeckillSkuDetail(Long seckillSkuId) {
        if (!bloomFilterHelper.mightContain(seckillSkuId)) {
            throw new BusinessException("秒杀商品不存在");
        }

        String skuKey = SECKILL_SKU_PREFIX + seckillSkuId;
        Object cacheObj = redisUtil.get(skuKey);
        if (cacheObj instanceof SeckillSkuVO) {
            return (SeckillSkuVO) cacheObj;
        }

        SmsSeckillSku sku = seckillSkuMapper.selectById(seckillSkuId);
        if (sku == null) {
            throw new BusinessException("秒杀商品不存在");
        }

        SeckillSkuVO vo = convertToSkuVO(sku);
        redisUtil.set(skuKey, vo);

        return vo;
    }

    private static final String SECKILL_SCRIPT = 
            "local stockKey = KEYS[1]\n" +
            "local userSetKey = KEYS[2]\n" +
            "local userId = ARGV[1]\n" +
            "\n" +
            "if redis.call('SISMEMBER', userSetKey, userId) == 1 then\n" +
            "    return 2\n" +
            "end\n" +
            "\n" +
            "local stock = tonumber(redis.call('GET', stockKey) or '0')\n" +
            "if stock <= 0 then\n" +
            "    return 3\n" +
            "end\n" +
            "\n" +
            "redis.call('DECR', stockKey)\n" +
            "redis.call('SADD', userSetKey, userId)\n" +
            "return 1";

    @Override
    public String seckill(Long userId, Long seckillSkuId) {
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        String rateLimitKey = "seckill:" + seckillSkuId + ":user:" + userId;
        if (!rateLimiter.tryAcquire(rateLimitKey, SECKILL_RATE_LIMIT_COUNT, SECKILL_RATE_LIMIT_WINDOW, TimeUnit.SECONDS)) {
            throw new BusinessException("请求过于频繁，请稍后再试");
        }

        if (!bloomFilterHelper.mightContain(seckillSkuId)) {
            throw new BusinessException("秒杀商品不存在");
        }

        SmsSeckillSku sku = seckillSkuMapper.selectById(seckillSkuId);
        if (sku == null) {
            throw new BusinessException("秒杀商品不存在");
        }

        SmsSeckillActivity activity = getById(sku.getActivityId());
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getStartTime())) {
            throw new BusinessException("活动尚未开始");
        }
        if (now.isAfter(activity.getEndTime())) {
            throw new BusinessException("活动已结束");
        }

        String userSetKey = SECKILL_USER_PREFIX + seckillSkuId;
        String stockKey = SECKILL_STOCK_PREFIX + seckillSkuId;

        DefaultRedisScript<Long> script = new DefaultRedisScript<>(SECKILL_SCRIPT, Long.class);
        Long result = redisTemplate.execute(script, 
                Arrays.asList(stockKey, userSetKey), 
                String.valueOf(userId));

        if (result == 2) {
            throw new BusinessException("您已秒杀过该商品");
        }
        if (result == 3) {
            throw new BusinessException("商品已售罄");
        }
        if (result != 1) {
            throw new BusinessException("秒杀失败，请稍后再试");
        }

        String orderNo = String.valueOf(SnowFlakeUtil.generateId());
        String orderKey = SECKILL_ORDER_PREFIX + orderNo;
        redisUtil.hset(orderKey, "userId", userId);
        redisUtil.hset(orderKey, "seckillSkuId", seckillSkuId);
        redisUtil.hset(orderKey, "status", "pending");
        redisUtil.expire(orderKey, 24, TimeUnit.HOURS);

        String resultKey = SECKILL_RESULT_PREFIX + userId + ":" + seckillSkuId;
        redisUtil.set(resultKey, orderNo, 24, TimeUnit.HOURS);

        return orderNo;
    }

    @Override
    public String getSeckillResult(Long seckillSkuId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        String resultKey = SECKILL_RESULT_PREFIX + userId + ":" + seckillSkuId;
        Object result = redisUtil.get(resultKey);
        if (result != null) {
            return result.toString();
        }

        String userSetKey = SECKILL_USER_PREFIX + seckillSkuId;
        if (redisUtil.sIsMember(userSetKey, userId)) {
            return "processing";
        }

        return "failed";
    }

    @Override
    public void preheatSeckillStock(Long activityId) {
        SmsSeckillActivity activity = getById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        LambdaQueryWrapper<SmsSeckillSku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsSeckillSku::getActivityId, activityId);
        List<SmsSeckillSku> skuList = seckillSkuMapper.selectList(wrapper);

        for (SmsSeckillSku sku : skuList) {
            String stockKey = SECKILL_STOCK_PREFIX + sku.getId();
            redisUtil.set(stockKey, sku.getStock());
        }
    }

    @Override
    public void preheatSeckillProducts(Long activityId) {
        SmsSeckillActivity activity = getById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        LambdaQueryWrapper<SmsSeckillSku> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsSeckillSku::getActivityId, activityId)
                .orderByAsc(SmsSeckillSku::getSort);
        List<SmsSeckillSku> skuList = seckillSkuMapper.selectList(wrapper);

        String skuListKey = SECKILL_SKU_PREFIX + "list:" + activityId;
        redisUtil.del(skuListKey);

        for (SmsSeckillSku sku : skuList) {
            SeckillSkuVO vo = convertToSkuVO(sku);
            redisUtil.set(SECKILL_SKU_PREFIX + sku.getId(), vo);
            redisUtil.rPush(skuListKey, vo);
            bloomFilterHelper.add(sku.getId());
        }
    }

    private SeckillSkuVO convertToSkuVO(SmsSeckillSku sku) {
        SeckillSkuVO vo = new SeckillSkuVO();
        BeanUtils.copyProperties(sku, vo);
        vo.setProductId(sku.getSpuId());

        PmsProductSpu spu = productSpuMapper.selectById(sku.getSpuId());
        if (spu != null) {
            vo.setName(spu.getName());
            vo.setImage(spu.getMainImage());
        }

        PmsProductSku productSku = productSkuMapper.selectById(sku.getSkuId());
        if (productSku != null) {
            vo.setSkuSpec(productSku.getSpecValues());
            if (sku.getOriginalPrice() == null) {
                vo.setOriginalPrice(productSku.getPrice());
            }
        }

        if (sku.getOriginalPrice() != null && sku.getSeckillPrice() != null) {
            BigDecimal discountAmount = sku.getOriginalPrice().subtract(sku.getSeckillPrice());
            vo.setDiscountAmount(discountAmount);

            if (sku.getOriginalPrice().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal discountPercent = sku.getSeckillPrice()
                        .divide(sku.getOriginalPrice(), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("10"));
                vo.setDiscountPercent(discountPercent.setScale(1, RoundingMode.HALF_UP) + "折");
            }
        }

        vo.setTotalStock(sku.getOriginalStock());

        String stockKey = SECKILL_STOCK_PREFIX + sku.getId();
        Object stockObj = redisUtil.get(stockKey);
        if (stockObj != null) {
            vo.setStock(Integer.parseInt(stockObj.toString()));
        }

        return vo;
    }

    @Override
    public List<SeckillSkuVO> listAllCurrentSeckillSkus() {
        LocalDateTime now = LocalDateTime.now();
        
        LambdaQueryWrapper<SmsSeckillActivity> activityWrapper = new LambdaQueryWrapper<>();
        activityWrapper.eq(SmsSeckillActivity::getStatus, 1)
                .le(SmsSeckillActivity::getStartTime, now)
                .ge(SmsSeckillActivity::getEndTime, now);
        List<SmsSeckillActivity> activities = list(activityWrapper);
        
        if (activities.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> activityIds = activities.stream()
                .map(SmsSeckillActivity::getId)
                .collect(Collectors.toList());
        
        LambdaQueryWrapper<SmsSeckillSku> skuWrapper = new LambdaQueryWrapper<>();
        skuWrapper.in(SmsSeckillSku::getActivityId, activityIds)
                .orderByAsc(SmsSeckillSku::getSort);
        List<SmsSeckillSku> skuList = seckillSkuMapper.selectList(skuWrapper);
        
        List<SeckillSkuVO> voList = new ArrayList<>();
        for (SmsSeckillSku sku : skuList) {
            SeckillSkuVO vo = convertToSkuVO(sku);
            voList.add(vo);
        }
        
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateActivityStatus(Long id, Integer status) {
        SmsSeckillActivity activity = getById(id);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        activity.setStatus(status);
        updateById(activity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSeckillSku(Long id) {
        SmsSeckillSku sku = seckillSkuMapper.selectById(id);
        if (sku == null) {
            throw new BusinessException("秒杀商品不存在");
        }
        seckillSkuMapper.deleteById(id);
        redisUtil.del(SECKILL_STOCK_PREFIX + id);
        redisUtil.del(SECKILL_SKU_PREFIX + id);
        redisUtil.del(SECKILL_USER_PREFIX + id);
    }
}
