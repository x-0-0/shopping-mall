package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.CouponAddDTO;
import com.ecommerce.dto.CouponQueryDTO;
import com.ecommerce.dto.CouponUpdateDTO;
import com.ecommerce.entity.SmsCoupon;
import com.ecommerce.vo.CouponStatsVO;
import com.ecommerce.vo.CouponVO;
import com.ecommerce.vo.UserCouponVO;

import java.math.BigDecimal;
import java.util.List;

public interface SmsCouponService extends IService<SmsCoupon> {

    PageResult<CouponVO> listPage(CouponQueryDTO dto);

    CouponVO getDetail(Long id);

    void add(CouponAddDTO dto);

    void update(CouponUpdateDTO dto);

    void delete(Long id);

    void publish(Long id);

    PageResult<CouponVO> listAvailable(Integer pageNum, Integer pageSize);

    void receiveCoupon(Long couponId);

    List<UserCouponVO> listMyCoupons(Integer status);

    List<UserCouponVO> getAvailableCoupons(Long userId, BigDecimal amount);

    void useCoupon(Long userCouponId, Long orderId);

    void returnCoupon(Long userCouponId);

    CouponStatsVO getStats(Long couponId);
}
