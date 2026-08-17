package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.PmsBanner;

import java.util.List;
import java.util.Map;

public interface PmsBannerService extends IService<PmsBanner> {

    PageResult<PmsBanner> listPage(Map<String, Object> params);

    void updateStatus(Long id, Integer status);

    List<PmsBanner> listActive();
}