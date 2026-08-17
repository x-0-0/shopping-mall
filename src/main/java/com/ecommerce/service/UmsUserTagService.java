package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.UmsUserTag;

import java.util.List;
import java.util.Map;

public interface UmsUserTagService extends IService<UmsUserTag> {

    PageResult<UmsUserTag> listPage(Map<String, Object> params);

    void add(UmsUserTag tag);

    void updateTag(UmsUserTag tag);

    void deleteById(Long id);
}