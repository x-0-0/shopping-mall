package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.PmsBanner;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.PmsBannerMapper;
import com.ecommerce.service.PmsBannerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PmsBannerServiceImpl extends ServiceImpl<PmsBannerMapper, PmsBanner> implements PmsBannerService {

    @Override
    public PageResult<PmsBanner> listPage(Map<String, Object> params) {
        Integer pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        Integer pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        String position = params.get("position") != null ? params.get("position").toString() : null;
        Integer status = params.get("status") != null ? Integer.parseInt(params.get("status").toString()) : null;

        Page<PmsBanner> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PmsBanner> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(position)) {
            wrapper.eq(PmsBanner::getPosition, position);
        }
        if (status != null) {
            wrapper.eq(PmsBanner::getStatus, status);
        }
        wrapper.orderByDesc(PmsBanner::getSortOrder).orderByDesc(PmsBanner::getCreateTime);
        page = page(page, wrapper);

        List<PmsBanner> records = page.getRecords().stream().collect(Collectors.toList());
        return PageResult.of(records, page.getTotal(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        PmsBanner banner = getById(id);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        banner.setStatus(status);
        updateById(banner);
    }

    @Override
    public List<PmsBanner> listActive() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<PmsBanner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsBanner::getStatus, 1);
        wrapper.le(PmsBanner::getStartTime, now);
        wrapper.ge(PmsBanner::getEndTime, now);
        wrapper.orderByDesc(PmsBanner::getSortOrder).orderByDesc(PmsBanner::getCreateTime);
        return list(wrapper);
    }
}