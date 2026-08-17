package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.PmsProductReview;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.PmsProductReviewMapper;
import com.ecommerce.service.PmsProductReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PmsProductReviewServiceImpl implements PmsProductReviewService {

    @Autowired
    private PmsProductReviewMapper reviewMapper;

    @Override
    public PageResult<PmsProductReview> listPage(Integer pageNum, Integer pageSize, Long spuId, Integer status, Integer score) {
        Page<PmsProductReview> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PmsProductReview> wrapper = new LambdaQueryWrapper<>();
        if (spuId != null) {
            wrapper.eq(PmsProductReview::getSpuId, spuId);
        }
        if (status != null) {
            wrapper.eq(PmsProductReview::getStatus, status);
        }
        if (score != null) {
            wrapper.eq(PmsProductReview::getScore, score);
        }
        wrapper.orderByDesc(PmsProductReview::getCreateTime);
        IPage<PmsProductReview> result = reviewMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), pageNum, pageSize);
    }

    @Override
    public PmsProductReview getById(Long id) {
        return reviewMapper.selectById(id);
    }

    @Override
    public void add(PmsProductReview review) {
        reviewMapper.insert(review);
    }

    @Override
    public void update(PmsProductReview review) {
        reviewMapper.updateById(review);
    }

    @Override
    public void delete(Long id) {
        reviewMapper.deleteById(id);
    }

    @Override
    public void audit(Long id, Integer status) {
        PmsProductReview review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        review.setStatus(status);
        reviewMapper.updateById(review);
    }

    @Override
    public void reply(Long id, String content) {
        PmsProductReview review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        review.setReply(content);
        reviewMapper.updateById(review);
    }

    @Override
    public List<PmsProductReview> listBySpuId(Long spuId) {
        LambdaQueryWrapper<PmsProductReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProductReview::getSpuId, spuId);
        wrapper.orderByDesc(PmsProductReview::getCreateTime);
        return reviewMapper.selectList(wrapper);
    }

    @Override
    public long countBySpuId(Long spuId) {
        LambdaQueryWrapper<PmsProductReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProductReview::getSpuId, spuId);
        return reviewMapper.selectCount(wrapper);
    }
}