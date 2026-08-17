package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.PromotionAddDTO;
import com.ecommerce.entity.SmsPromotion;
import com.ecommerce.vo.PromotionVO;

import java.math.BigDecimal;
import java.util.List;

public interface SmsPromotionService extends IService<SmsPromotion> {

    PageResult<PromotionVO> listPage(Integer pageNum, Integer pageSize, String name, Integer type, Integer status);

    PromotionVO getDetail(Long id);

    void add(PromotionAddDTO dto);

    void update(PromotionAddDTO dto);

    void delete(Long id);

    List<PromotionVO> listAvailable();

    BigDecimal calculateBestDiscount(BigDecimal amount);

    void cachePromotions();
}
