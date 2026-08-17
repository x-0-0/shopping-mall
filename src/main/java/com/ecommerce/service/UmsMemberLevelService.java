package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.entity.UmsMemberLevel;

import java.util.List;

public interface UmsMemberLevelService extends IService<UmsMemberLevel> {

    List<UmsMemberLevel> listAll();

    void add(UmsMemberLevel level);

    void updateLevel(UmsMemberLevel level);

    void deleteById(Long id);
}