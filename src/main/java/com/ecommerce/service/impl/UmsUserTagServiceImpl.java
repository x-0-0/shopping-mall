package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.UmsUserTag;
import com.ecommerce.entity.UmsUserTagRelation;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.UmsUserTagMapper;
import com.ecommerce.mapper.UmsUserTagRelationMapper;
import com.ecommerce.service.UmsUserTagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Map;

@Service
public class UmsUserTagServiceImpl extends ServiceImpl<UmsUserTagMapper, UmsUserTag> implements UmsUserTagService {

    @Resource
    private UmsUserTagMapper tagMapper;

    @Resource
    private UmsUserTagRelationMapper relationMapper;

    @Override
    public PageResult<UmsUserTag> listPage(Map<String, Object> params) {
        Integer pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        Integer pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        String name = (String) params.get("name");
        Integer type = params.get("type") != null ? Integer.parseInt(params.get("type").toString()) : null;

        Page<UmsUserTag> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UmsUserTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserTag::getDeleted, 0);
        if (name != null && !name.isEmpty()) {
            wrapper.like(UmsUserTag::getName, name);
        }
        if (type != null) {
            wrapper.eq(UmsUserTag::getType, type);
        }
        wrapper.orderByAsc(UmsUserTag::getType).orderByAsc(UmsUserTag::getId);

        page = tagMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(UmsUserTag tag) {
        LambdaQueryWrapper<UmsUserTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserTag::getName, tag.getName())
                .eq(UmsUserTag::getDeleted, 0);
        if (tagMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("标签名称已存在");
        }
        tagMapper.insert(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTag(UmsUserTag tag) {
        UmsUserTag exist = tagMapper.selectById(tag.getId());
        if (exist == null || exist.getDeleted() == 1) {
            throw new BusinessException("标签不存在");
        }
        tagMapper.updateById(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        UmsUserTag tag = tagMapper.selectById(id);
        if (tag == null || tag.getDeleted() == 1) {
            throw new BusinessException("标签不存在");
        }

        LambdaUpdateWrapper<UmsUserTag> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UmsUserTag::getId, id).set(UmsUserTag::getDeleted, 1);
        tagMapper.update(null, updateWrapper);

        LambdaQueryWrapper<UmsUserTagRelation> relationWrapper = new LambdaQueryWrapper<>();
        relationWrapper.eq(UmsUserTagRelation::getTagId, id);
        relationMapper.delete(relationWrapper);
    }
}