package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.context.UserContext;
import com.ecommerce.dto.CouponAddDTO;
import com.ecommerce.dto.CouponQueryDTO;
import com.ecommerce.dto.CouponUpdateDTO;
import com.ecommerce.entity.SmsCoupon;
import com.ecommerce.entity.SmsUserCoupon;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.SmsCouponMapper;
import com.ecommerce.mapper.SmsUserCouponMapper;
import com.ecommerce.service.SmsCouponService;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.CouponStatsVO;
import com.ecommerce.vo.CouponVO;
import com.ecommerce.vo.UserCouponVO;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class SmsCouponServiceImpl extends ServiceImpl<SmsCouponMapper, SmsCoupon> implements SmsCouponService {

    private static final String COUPON_STOCK_PREFIX = "coupon:stock:";
    private static final String COUPON_USER_PREFIX = "coupon:user:";
    private static final String COUPON_LOCK_PREFIX = "coupon:lock:";
    private static final long COUPON_LOCK_WAIT_TIME = 3;
    private static final long COUPON_LOCK_LEASE_TIME = 10;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private SmsUserCouponMapper userCouponMapper;

    @Override
    public PageResult<CouponVO> listPage(CouponQueryDTO dto) {
        Page<SmsCoupon> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<SmsCoupon> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getName())) {
            wrapper.like(SmsCoupon::getName, dto.getName());
        }
        if (dto.getType() != null) {
            wrapper.eq(SmsCoupon::getType, dto.getType());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(SmsCoupon::getStatus, dto.getStatus());
        }
        if (dto.getUseType() != null) {
            wrapper.eq(SmsCoupon::getUseType, dto.getUseType());
        }
        wrapper.orderByDesc(SmsCoupon::getCreateTime);
        page = page(page, wrapper);

        List<CouponVO> voList = page.getRecords().stream().map(coupon -> {
            CouponVO vo = new CouponVO();
            BeanUtils.copyProperties(coupon, vo);
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(voList, page.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    @Override
    public CouponVO getDetail(Long id) {
        SmsCoupon coupon = getById(id);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        CouponVO vo = new CouponVO();
        BeanUtils.copyProperties(coupon, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(CouponAddDTO dto) {
        SmsCoupon coupon = new SmsCoupon();
        BeanUtils.copyProperties(dto, coupon);
        coupon.setReceiveCount(0);
        coupon.setUseCount(0);
        save(coupon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CouponUpdateDTO dto) {
        SmsCoupon coupon = getById(dto.getId());
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        BeanUtils.copyProperties(dto, coupon);
        updateById(coupon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SmsCoupon coupon = getById(id);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        removeById(id);
        redisUtil.del(COUPON_STOCK_PREFIX + id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id) {
        SmsCoupon coupon = getById(id);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        coupon.setStatus(1);
        updateById(coupon);
        cacheCouponStock(coupon);
    }

    @Override
    public PageResult<CouponVO> listAvailable(Integer pageNum, Integer pageSize) {
        LocalDateTime now = LocalDateTime.now();
        Page<SmsCoupon> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SmsCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsCoupon::getStatus, 1)
                .lt(SmsCoupon::getStartTime, now)
                .gt(SmsCoupon::getEndTime, now)
                .orderByDesc(SmsCoupon::getCreateTime);
        page = page(page, wrapper);

        List<CouponVO> voList = page.getRecords().stream().map(coupon -> {
            CouponVO vo = new CouponVO();
            BeanUtils.copyProperties(coupon, vo);
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(voList, page.getTotal(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receiveCoupon(Long couponId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        SmsCoupon coupon = getById(couponId);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }

        if (coupon.getStatus() != 1) {
            throw new BusinessException("优惠券未发布");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime())) {
            throw new BusinessException("活动尚未开始");
        }
        if (now.isAfter(coupon.getEndTime())) {
            throw new BusinessException("活动已结束");
        }

        String userSetKey = COUPON_USER_PREFIX + couponId;
        long receivedCount = redisUtil.sCard(userSetKey);
        if (coupon.getPerLimit() != null && receivedCount >= coupon.getPerLimit()) {
            if (redisUtil.sIsMember(userSetKey, userId)) {
                long userReceived = countUserReceivedCoupon(userId, couponId);
                if (userReceived >= coupon.getPerLimit()) {
                    throw new BusinessException("已达到领取上限");
                }
            }
        }

        String stockKey = COUPON_STOCK_PREFIX + couponId;
        String lockKey = COUPON_LOCK_PREFIX + couponId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (lock.tryLock(COUPON_LOCK_WAIT_TIME, COUPON_LOCK_LEASE_TIME, TimeUnit.SECONDS)) {
                try {
                    Integer stock = getCouponStockFromRedis(couponId);
                    if (stock == null || stock <= 0) {
                        throw new BusinessException("优惠券已领完");
                    }

                    long decrResult = redisUtil.decr(stockKey, 1);
                    if (decrResult < 0) {
                        redisUtil.incr(stockKey, 1);
                        throw new BusinessException("优惠券已领完");
                    }

                    SmsUserCoupon userCoupon = new SmsUserCoupon();
                    userCoupon.setCouponId(couponId);
                    userCoupon.setUserId(userId);
                    userCoupon.setCouponCode(generateCouponCode());
                    userCoupon.setStatus(0);
                    userCoupon.setStartTime(coupon.getStartTime());
                    userCoupon.setEndTime(coupon.getEndTime());
                    userCouponMapper.insert(userCoupon);

                    redisUtil.sAdd(userSetKey, userId);

                    coupon.setReceiveCount(coupon.getReceiveCount() + 1);
                    updateById(coupon);
                } finally {
                    lock.unlock();
                }
            } else {
                throw new BusinessException("领取人数过多，请稍后再试");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("领取失败，请稍后再试");
        }
    }

    @Override
    public List<UserCouponVO> listMyCoupons(Integer status) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        LambdaQueryWrapper<SmsUserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsUserCoupon::getUserId, userId);

        if (status != null) {
            if (status == 2) {
                wrapper.and(w -> w.eq(SmsUserCoupon::getStatus, 2)
                        .or()
                        .lt(SmsUserCoupon::getEndTime, LocalDateTime.now()));
            } else {
                wrapper.eq(SmsUserCoupon::getStatus, status)
                        .gt(SmsUserCoupon::getEndTime, LocalDateTime.now());
            }
        }

        wrapper.orderByDesc(SmsUserCoupon::getCreateTime);
        List<SmsUserCoupon> userCouponList = userCouponMapper.selectList(wrapper);

        return buildUserCouponVOList(userCouponList);
    }

    @Override
    public List<UserCouponVO> getAvailableCoupons(Long userId, BigDecimal amount) {
        LambdaQueryWrapper<SmsUserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsUserCoupon::getUserId, userId)
                .eq(SmsUserCoupon::getStatus, 0)
                .gt(SmsUserCoupon::getEndTime, LocalDateTime.now());
        List<SmsUserCoupon> userCouponList = userCouponMapper.selectList(wrapper);

        List<UserCouponVO> result = new ArrayList<>();
        for (SmsUserCoupon userCoupon : userCouponList) {
            SmsCoupon coupon = getById(userCoupon.getCouponId());
            if (coupon != null && amount.compareTo(coupon.getMinPoint()) >= 0) {
                UserCouponVO vo = new UserCouponVO();
                BeanUtils.copyProperties(userCoupon, vo);
                vo.setCouponName(coupon.getName());
                vo.setAmount(coupon.getAmount());
                vo.setMinPoint(coupon.getMinPoint());
                vo.setType(coupon.getType());
                result.add(vo);
            }
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void useCoupon(Long userCouponId, Long orderId) {
        Long userId = UserContext.getUserId();
        SmsUserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (!userCoupon.getUserId().equals(userId)) {
            throw new BusinessException("无权使用该优惠券");
        }
        if (userCoupon.getStatus() != 0) {
            throw new BusinessException("优惠券状态异常");
        }
        if (LocalDateTime.now().isAfter(userCoupon.getEndTime())) {
            throw new BusinessException("优惠券已过期");
        }

        userCoupon.setStatus(1);
        userCoupon.setUseTime(LocalDateTime.now());
        userCoupon.setOrderId(orderId);
        userCouponMapper.updateById(userCoupon);

        SmsCoupon coupon = getById(userCoupon.getCouponId());
        if (coupon != null) {
            coupon.setUseCount(coupon.getUseCount() + 1);
            updateById(coupon);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnCoupon(Long userCouponId) {
        SmsUserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null) {
            return;
        }
        if (userCoupon.getStatus() != 1) {
            return;
        }

        userCoupon.setStatus(0);
        userCoupon.setUseTime(null);
        userCoupon.setOrderId(null);
        userCoupon.setOrderSn(null);
        userCouponMapper.updateById(userCoupon);

        SmsCoupon coupon = getById(userCoupon.getCouponId());
        if (coupon != null) {
            coupon.setUseCount(coupon.getUseCount() - 1);
            updateById(coupon);
        }
    }

    @Override
    public CouponStatsVO getStats(Long couponId) {
        SmsCoupon coupon = getById(couponId);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }

        CouponStatsVO statsVO = new CouponStatsVO();
        statsVO.setName(coupon.getName());
        statsVO.setPublishCount(coupon.getPublishCount());
        statsVO.setReceiveCount(coupon.getReceiveCount());
        statsVO.setUseCount(coupon.getUseCount());

        LambdaQueryWrapper<SmsUserCoupon> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SmsUserCoupon::getCouponId, couponId);
        statsVO.setReceiveUsers(userCouponMapper.selectCount(userWrapper));

        LambdaQueryWrapper<SmsUserCoupon> usedWrapper = new LambdaQueryWrapper<>();
        usedWrapper.eq(SmsUserCoupon::getCouponId, couponId)
                .eq(SmsUserCoupon::getStatus, 1);
        statsVO.setUseUsers(userCouponMapper.selectCount(usedWrapper));

        statsVO.setUseAmount(BigDecimal.ZERO);

        List<CouponStatsVO.ReceiveTrend> trendList = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            String date = LocalDateTime.now().minusDays(i).toLocalDate().toString();
            CouponStatsVO.ReceiveTrend trend = new CouponStatsVO.ReceiveTrend();
            trend.setDate(date);
            trend.setCount(0);
            trendList.add(trend);
        }
        statsVO.setReceiveTrend(trendList);

        return statsVO;
    }

    private void cacheCouponStock(SmsCoupon coupon) {
        String stockKey = COUPON_STOCK_PREFIX + coupon.getId();
        int availableStock = coupon.getPublishCount() - coupon.getReceiveCount();
        if (availableStock < 0) {
            availableStock = 0;
        }
        redisUtil.set(stockKey, availableStock);
    }

    private Integer getCouponStockFromRedis(Long couponId) {
        String stockKey = COUPON_STOCK_PREFIX + couponId;
        Object stockObj = redisUtil.get(stockKey);
        if (stockObj == null) {
            SmsCoupon coupon = getById(couponId);
            if (coupon != null) {
                int availableStock = coupon.getPublishCount() - coupon.getReceiveCount();
                redisUtil.set(stockKey, availableStock);
                return availableStock;
            }
            return null;
        }
        return Integer.parseInt(stockObj.toString());
    }

    private long countUserReceivedCoupon(Long userId, Long couponId) {
        LambdaQueryWrapper<SmsUserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsUserCoupon::getUserId, userId)
                .eq(SmsUserCoupon::getCouponId, couponId);
        return userCouponMapper.selectCount(wrapper);
    }

    private String generateCouponCode() {
        return UUID.randomUUID().toString().replace("-", "").toUpperCase().substring(0, 16);
    }

    private List<UserCouponVO> buildUserCouponVOList(List<SmsUserCoupon> userCouponList) {
        List<UserCouponVO> voList = new ArrayList<>();
        for (SmsUserCoupon userCoupon : userCouponList) {
            UserCouponVO vo = new UserCouponVO();
            BeanUtils.copyProperties(userCoupon, vo);
            SmsCoupon coupon = getById(userCoupon.getCouponId());
            if (coupon != null) {
                vo.setCouponName(coupon.getName());
                vo.setAmount(coupon.getAmount());
                vo.setMinPoint(coupon.getMinPoint());
                vo.setType(coupon.getType());
            }
            voList.add(vo);
        }
        return voList;
    }
}
