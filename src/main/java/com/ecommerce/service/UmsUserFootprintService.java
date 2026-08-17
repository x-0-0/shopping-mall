package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.UmsUserFootprint;
import com.ecommerce.vo.FootprintVO;

public interface UmsUserFootprintService extends IService<UmsUserFootprint> {

    PageResult<FootprintVO> list(Integer pageNum, Integer pageSize);

    void addFootprint(Long productId);

    void delete(Long id);

    void clear();
}
