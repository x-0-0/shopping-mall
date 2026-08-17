package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.PmsDict;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.PmsDictMapper;
import com.ecommerce.service.PmsDictService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PmsDictServiceImpl extends ServiceImpl<PmsDictMapper, PmsDict> implements PmsDictService {

    @Override
    public PageResult<PmsDict> listPage(Map<String, Object> params) {
        Integer pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        Integer pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        String type = params.get("type") != null ? params.get("type").toString() : null;
        String name = params.get("name") != null ? params.get("name").toString() : null;

        Page<PmsDict> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PmsDict> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(type)) {
            wrapper.like(PmsDict::getType, type);
        }
        if (StringUtils.hasText(name)) {
            wrapper.like(PmsDict::getName, name);
        }
        wrapper.orderByDesc(PmsDict::getSortOrder).orderByDesc(PmsDict::getCreateTime);
        page = page(page, wrapper);

        List<PmsDict> records = page.getRecords().stream().collect(Collectors.toList());
        return PageResult.of(records, page.getTotal(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        PmsDict dict = getById(id);
        if (dict == null) {
            throw new BusinessException("字典不存在");
        }
        dict.setStatus(status);
        updateById(dict);
    }
}