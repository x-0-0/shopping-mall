package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.PmsDict;

import java.util.Map;

public interface PmsDictService extends IService<PmsDict> {

    PageResult<PmsDict> listPage(Map<String, Object> params);

    void updateStatus(Long id, Integer status);
}