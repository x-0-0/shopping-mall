package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.UmsUserFavorite;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.UmsUserFavoriteMapper;
import com.ecommerce.service.UmsUserFavoriteService;
import com.ecommerce.context.UserContext;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.FavoriteVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UmsUserFavoriteServiceImpl extends ServiceImpl<UmsUserFavoriteMapper, UmsUserFavorite> implements UmsUserFavoriteService {

    private static final String FAVORITE_PREFIX = "user:favorite:";

    @Resource
    private RedisUtil redisUtil;

    @Override
    public PageResult<FavoriteVO> list(Integer pageNum, Integer pageSize) {
        Long userId = UserContext.getUserId();
        Page<UmsUserFavorite> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UmsUserFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserFavorite::getUserId, userId)
                .orderByDesc(UmsUserFavorite::getCreateTime);
        page(page, wrapper);
        List<FavoriteVO> list = page.getRecords().stream().map(favorite -> {
            FavoriteVO vo = new FavoriteVO();
            BeanUtils.copyProperties(favorite, vo);
            return vo;
        }).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    @Override
    public void add(Long productId) {
        Long userId = UserContext.getUserId();
        String key = FAVORITE_PREFIX + userId;
        LambdaQueryWrapper<UmsUserFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserFavorite::getUserId, userId)
                .eq(UmsUserFavorite::getProductId, productId);
        UmsUserFavorite exist = getOne(wrapper);
        if (exist != null) {
            throw new BusinessException("已收藏该商品");
        }
        UmsUserFavorite favorite = new UmsUserFavorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        save(favorite);
        redisUtil.sAdd(key, productId);
    }

    @Override
    public void delete(Long productId) {
        Long userId = UserContext.getUserId();
        String key = FAVORITE_PREFIX + userId;
        LambdaQueryWrapper<UmsUserFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserFavorite::getUserId, userId)
                .eq(UmsUserFavorite::getProductId, productId);
        remove(wrapper);
        redisUtil.sRem(key, productId);
    }

    @Override
    public boolean isFavorite(Long productId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return false;
        }
        String key = FAVORITE_PREFIX + userId;
        Boolean member = redisUtil.sIsMember(key, productId);
        if (member != null && member) {
            return true;
        }
        LambdaQueryWrapper<UmsUserFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserFavorite::getUserId, userId)
                .eq(UmsUserFavorite::getProductId, productId);
        UmsUserFavorite exist = getOne(wrapper);
        if (exist != null) {
            redisUtil.sAdd(key, productId);
            return true;
        }
        return false;
    }
}
