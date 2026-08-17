package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.PromotionAddDTO;
import com.ecommerce.entity.SmsPromotion;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.SmsPromotionMapper;
import com.ecommerce.service.SmsPromotionService;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.PromotionVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SmsPromotionServiceImpl extends ServiceImpl<SmsPromotionMapper, SmsPromotion> implements SmsPromotionService {

    private static final String PROMOTION_CACHE_KEY = "promotion:available";
    private static final String PROMOTION_ALL_KEY = "promotion:all";

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public PageResult<PromotionVO> listPage(Integer pageNum, Integer pageSize, String name, Integer type, Integer status) {
        Page<SmsPromotion> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SmsPromotion> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(SmsPromotion::getName, name);
        }
        if (type != null) {
            wrapper.eq(SmsPromotion::getType, type);
        }
        if (status != null) {
            wrapper.eq(SmsPromotion::getStatus, status);
        }
        wrapper.orderByAsc(SmsPromotion::getSort, SmsPromotion::getCreateTime);
        page = page(page, wrapper);

        List<PromotionVO> voList = page.getRecords().stream().map(promotion -> {
            PromotionVO vo = new PromotionVO();
            BeanUtils.copyProperties(promotion, vo);
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(voList, page.getTotal(), pageNum, pageSize);
    }

    @Override
    public PromotionVO getDetail(Long id) {
        SmsPromotion promotion = getById(id);
        if (promotion == null) {
            throw new BusinessException("营销活动不存在");
        }
        PromotionVO vo = new PromotionVO();
        BeanUtils.copyProperties(promotion, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(PromotionAddDTO dto) {
        SmsPromotion promotion = new SmsPromotion();
        BeanUtils.copyProperties(dto, promotion);
        save(promotion);
        cachePromotions();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(PromotionAddDTO dto) {
        SmsPromotion promotion = getById(dto.getId());
        if (promotion == null) {
            throw new BusinessException("营销活动不存在");
        }
        BeanUtils.copyProperties(dto, promotion);
        updateById(promotion);
        cachePromotions();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SmsPromotion promotion = getById(id);
        if (promotion == null) {
            throw new BusinessException("营销活动不存在");
        }
        removeById(id);
        cachePromotions();
    }

    @Override
    public List<PromotionVO> listAvailable() {
        Object cacheObj = redisUtil.get(PROMOTION_CACHE_KEY);
        if (cacheObj instanceof List) {
            List<?> list = (List<?>) cacheObj;
            if (!list.isEmpty() && list.get(0) instanceof PromotionVO) {
                return (List<PromotionVO>) list;
            }
        }

        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<SmsPromotion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsPromotion::getStatus, 1)
                .le(SmsPromotion::getStartTime, now)
                .ge(SmsPromotion::getEndTime, now)
                .orderByAsc(SmsPromotion::getSort);
        List<SmsPromotion> promotionList = list(wrapper);

        List<PromotionVO> voList = new ArrayList<>();
        for (SmsPromotion promotion : promotionList) {
            PromotionVO vo = new PromotionVO();
            BeanUtils.copyProperties(promotion, vo);
            voList.add(vo);
        }

        redisUtil.set(PROMOTION_CACHE_KEY, voList);
        return voList;
    }

    @Override
    public BigDecimal calculateBestDiscount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        List<PromotionVO> availablePromotions = listAvailable();
        if (availablePromotions == null || availablePromotions.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal bestDiscount = BigDecimal.ZERO;

        for (PromotionVO promotion : availablePromotions) {
            try {
                if (StringUtils.hasText(promotion.getRuleJson())) {
                    List<Map<String, Object>> rules = objectMapper.readValue(
                            promotion.getRuleJson(),
                            new TypeReference<List<Map<String, Object>>>() {}
                    );

                    for (Map<String, Object> rule : rules) {
                        BigDecimal minAmount = new BigDecimal(rule.get("min").toString());
                        if (amount.compareTo(minAmount) < 0) {
                            continue;
                        }

                        BigDecimal discount = BigDecimal.ZERO;

                        if (promotion.getType() == 1) {
                            discount = new BigDecimal(rule.get("reduce").toString());
                        } else if (promotion.getType() == 2) {
                            BigDecimal discountPercent = new BigDecimal(rule.get("discount").toString());
                            BigDecimal percent = discountPercent.divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                            discount = amount.multiply(BigDecimal.ONE.subtract(percent));
                        }

                        if (discount.compareTo(bestDiscount) > 0) {
                            bestDiscount = discount;
                        }
                    }
                }
            } catch (Exception e) {
                continue;
            }
        }

        if (bestDiscount.compareTo(amount) > 0) {
            bestDiscount = amount;
        }

        return bestDiscount.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public void cachePromotions() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<SmsPromotion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsPromotion::getStatus, 1)
                .le(SmsPromotion::getStartTime, now)
                .ge(SmsPromotion::getEndTime, now)
                .orderByAsc(SmsPromotion::getSort);
        List<SmsPromotion> promotionList = list(wrapper);

        List<PromotionVO> voList = new ArrayList<>();
        for (SmsPromotion promotion : promotionList) {
            PromotionVO vo = new PromotionVO();
            BeanUtils.copyProperties(promotion, vo);
            voList.add(vo);
        }

        redisUtil.set(PROMOTION_CACHE_KEY, voList);

        List<SmsPromotion> allPromotions = list(null);
        List<PromotionVO> allVoList = new ArrayList<>();
        for (SmsPromotion promotion : allPromotions) {
            PromotionVO vo = new PromotionVO();
            BeanUtils.copyProperties(promotion, vo);
            allVoList.add(vo);
        }
        redisUtil.set(PROMOTION_ALL_KEY, allVoList);
    }
}
