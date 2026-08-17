package com.ecommerce.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.context.UserContext;
import com.ecommerce.dto.CartAddDTO;
import com.ecommerce.dto.CartUpdateDTO;
import com.ecommerce.entity.PmsProductSku;
import com.ecommerce.entity.UmsUserCart;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.PmsProductSkuMapper;
import com.ecommerce.mapper.UmsUserCartMapper;
import com.ecommerce.service.UmsUserCartService;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.CartListVO;
import com.ecommerce.vo.CartVO;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class UmsUserCartServiceImpl extends ServiceImpl<UmsUserCartMapper, UmsUserCart> implements UmsUserCartService {

    private static final String CART_PREFIX = "mall:user:cart:";

    @Resource
    private PmsProductSkuMapper productSkuMapper;

    @Resource
    private RedisUtil redisUtil;

    @Override
    public CartListVO listCart() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        String cartKey = CART_PREFIX + userId;
        List<CartVO> voList = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalCount = 0;
        int checkedCount = 0;

        Map<Object, Object> cartMap = redisUtil.hmget(cartKey);
        if (cartMap != null && !cartMap.isEmpty()) {
            for (Map.Entry<Object, Object> entry : cartMap.entrySet()) {
                String skuId = entry.getKey().toString();
                String cartJson = entry.getValue().toString();
                CartVO vo = JSON.parseObject(cartJson, CartVO.class);
                
                PmsProductSku sku = productSkuMapper.selectById(Long.parseLong(skuId));
                if (sku != null && sku.getStatus() != null && sku.getStatus() == 1) {
                    vo.setStock(sku.getStock());
                    vo.setIsValid(true);
                } else {
                    vo.setStock(0);
                    vo.setIsValid(false);
                }

                BigDecimal itemTotal = vo.getPrice().multiply(BigDecimal.valueOf(vo.getQuantity()));
                vo.setTotalAmount(itemTotal);

                if (vo.getChecked() != null && vo.getChecked() == 1) {
                    totalAmount = totalAmount.add(itemTotal);
                    checkedCount++;
                }
                totalCount++;

                voList.add(vo);
            }
        } else {
            LambdaQueryWrapper<UmsUserCart> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UmsUserCart::getUserId, userId)
                    .orderByDesc(UmsUserCart::getCreateTime);
            List<UmsUserCart> cartList = baseMapper.selectList(wrapper);

            for (UmsUserCart cart : cartList) {
                CartVO vo = new CartVO();
                BeanUtils.copyProperties(cart, vo);

                PmsProductSku sku = productSkuMapper.selectById(cart.getSkuId());
                if (sku != null && sku.getStatus() != null && sku.getStatus() == 1) {
                    vo.setStock(sku.getStock());
                    vo.setIsValid(true);
                } else {
                    vo.setStock(0);
                    vo.setIsValid(false);
                }

                BigDecimal itemTotal = cart.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
                vo.setTotalAmount(itemTotal);

                if (vo.getChecked() != null && vo.getChecked() == 1) {
                    totalAmount = totalAmount.add(itemTotal);
                    checkedCount++;
                }
                totalCount++;

                voList.add(vo);

                String skuKey = String.valueOf(cart.getSkuId());
                redisUtil.hset(cartKey, skuKey, JSON.toJSONString(vo));
            }
            redisUtil.expire(cartKey, 7, TimeUnit.DAYS);
        }

        CartListVO result = new CartListVO();
        result.setItems(voList);
        result.setTotalCount(totalCount);
        result.setCheckedCount(checkedCount);
        result.setTotalAmount(totalAmount);
        result.setDiscountAmount(BigDecimal.ZERO);
        result.setPayAmount(totalAmount);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(CartAddDTO dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        PmsProductSku sku = productSkuMapper.selectById(dto.getSkuId());
        if (sku == null || sku.getStatus() == 0) {
            throw new BusinessException("商品不存在或已下架");
        }
        if (sku.getStock() == null || sku.getStock().compareTo(dto.getQuantity()) < 0) {
            throw new BusinessException("商品库存不足");
        }

        String cartKey = CART_PREFIX + userId;
        String skuKey = String.valueOf(dto.getSkuId());

        LambdaQueryWrapper<UmsUserCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserCart::getUserId, userId)
                .eq(UmsUserCart::getSkuId, dto.getSkuId());
        UmsUserCart existCart = getOne(wrapper);

        if (existCart != null) {
            int newQuantity = existCart.getQuantity() + dto.getQuantity();
            if (sku.getStock().compareTo(newQuantity) < 0) {
                throw new BusinessException("商品库存不足");
            }
            existCart.setQuantity(newQuantity);
            existCart.setUpdateTime(LocalDateTime.now());
            updateById(existCart);

            CartVO vo = new CartVO();
            BeanUtils.copyProperties(existCart, vo);
            vo.setStock(sku.getStock());
            vo.setIsValid(true);
            vo.setTotalAmount(existCart.getPrice().multiply(BigDecimal.valueOf(newQuantity)));
            redisUtil.hset(cartKey, skuKey, JSON.toJSONString(vo));
            redisUtil.expire(cartKey, 7, TimeUnit.DAYS);
        } else {
            UmsUserCart cart = new UmsUserCart();
            cart.setUserId(userId);
            cart.setSpuId(dto.getSpuId());
            cart.setSkuId(dto.getSkuId());
            cart.setProductName(sku.getSkuName());
            cart.setProductImage(sku.getImage());
            cart.setSpecValues(sku.getSpecValues());
            cart.setPrice(sku.getPrice());
            cart.setQuantity(dto.getQuantity());
            cart.setChecked(0);
            cart.setCreateTime(LocalDateTime.now());
            cart.setUpdateTime(LocalDateTime.now());
            save(cart);

            CartVO vo = new CartVO();
            BeanUtils.copyProperties(cart, vo);
            vo.setStock(sku.getStock());
            vo.setIsValid(true);
            vo.setTotalAmount(sku.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));
            redisUtil.hset(cartKey, skuKey, JSON.toJSONString(vo));
            redisUtil.expire(cartKey, 7, TimeUnit.DAYS);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CartUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        UmsUserCart cart = getById(dto.getId());
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车项不存在");
        }

        PmsProductSku sku = productSkuMapper.selectById(cart.getSkuId());
        if (sku == null) {
            throw new BusinessException("商品不存在");
        }

        if (dto.getQuantity() <= 0) {
            delete(dto.getId());
            return;
        }

        if (sku.getStock().compareTo(dto.getQuantity()) < 0) {
            throw new BusinessException("商品库存不足");
        }

        cart.setQuantity(dto.getQuantity());
        cart.setUpdateTime(LocalDateTime.now());
        updateById(cart);

        String cartKey = CART_PREFIX + userId;
        String skuKey = String.valueOf(cart.getSkuId());
        CartVO vo = new CartVO();
        BeanUtils.copyProperties(cart, vo);
        vo.setStock(sku.getStock());
        vo.setIsValid(true);
        vo.setTotalAmount(cart.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));
        redisUtil.hset(cartKey, skuKey, JSON.toJSONString(vo));
        redisUtil.expire(cartKey, 7, TimeUnit.DAYS);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        UmsUserCart cart = getById(id);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车项不存在");
        }

        removeById(id);

        String cartKey = CART_PREFIX + userId;
        String skuKey = String.valueOf(cart.getSkuId());
        redisUtil.hdel(cartKey, skuKey);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Long> ids) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        if (ids == null || ids.isEmpty()) {
            return;
        }

        LambdaQueryWrapper<UmsUserCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserCart::getUserId, userId)
                .in(UmsUserCart::getId, ids);
        List<UmsUserCart> cartList = baseMapper.selectList(wrapper);
        remove(wrapper);

        String cartKey = CART_PREFIX + userId;
        for (UmsUserCart cart : cartList) {
            String skuKey = String.valueOf(cart.getSkuId());
            redisUtil.hdel(cartKey, skuKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        LambdaQueryWrapper<UmsUserCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserCart::getUserId, userId);
        remove(wrapper);

        String cartKey = CART_PREFIX + userId;
        redisUtil.del(cartKey);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void check(Long id, boolean checked) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        UmsUserCart cart = getById(id);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车项不存在");
        }

        cart.setChecked(checked ? 1 : 0);
        cart.setUpdateTime(LocalDateTime.now());
        updateById(cart);

        String cartKey = CART_PREFIX + userId;
        String skuKey = String.valueOf(cart.getSkuId());
        PmsProductSku sku = productSkuMapper.selectById(cart.getSkuId());
        CartVO vo = new CartVO();
        BeanUtils.copyProperties(cart, vo);
        vo.setStock(sku != null ? sku.getStock() : 0);
        vo.setIsValid(sku != null && sku.getStatus() != null && sku.getStatus() == 1);
        vo.setTotalAmount(cart.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
        redisUtil.hset(cartKey, skuKey, JSON.toJSONString(vo));
        redisUtil.expire(cartKey, 7, TimeUnit.DAYS);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAll(boolean checked) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        baseMapper.updateAllChecked(userId, checked ? 1 : 0);

        String cartKey = CART_PREFIX + userId;
        redisUtil.del(cartKey);
    }

    @Override
    public CartVO getCartDetail(Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        UmsUserCart cart = getById(id);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车项不存在");
        }

        CartVO vo = new CartVO();
        BeanUtils.copyProperties(cart, vo);

        PmsProductSku sku = productSkuMapper.selectById(cart.getSkuId());
        if (sku != null && sku.getStatus() != null && sku.getStatus() == 1) {
            vo.setStock(sku.getStock());
            vo.setIsValid(true);
        } else {
            vo.setStock(0);
            vo.setIsValid(false);
        }

        BigDecimal itemTotal = cart.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
        vo.setTotalAmount(itemTotal);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearInvalidItems() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        LambdaQueryWrapper<UmsUserCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserCart::getUserId, userId);
        List<UmsUserCart> cartList = baseMapper.selectList(wrapper);

        List<Long> invalidIds = new ArrayList<>();
        for (UmsUserCart cart : cartList) {
            PmsProductSku sku = productSkuMapper.selectById(cart.getSkuId());
            if (sku == null || sku.getStatus() == null || sku.getStatus() != 1) {
                invalidIds.add(cart.getId());
            }
        }

        if (!invalidIds.isEmpty()) {
            removeByIds(invalidIds);
        }
    }
}