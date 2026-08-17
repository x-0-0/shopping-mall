package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.UmsUserFavorite;
import com.ecommerce.vo.FavoriteVO;

public interface UmsUserFavoriteService extends IService<UmsUserFavorite> {

    PageResult<FavoriteVO> list(Integer pageNum, Integer pageSize);

    void add(Long productId);

    void delete(Long productId);

    boolean isFavorite(Long productId);
}
