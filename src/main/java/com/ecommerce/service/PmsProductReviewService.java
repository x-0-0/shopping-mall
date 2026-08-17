package com.ecommerce.service;

import com.ecommerce.common.PageResult;
import com.ecommerce.entity.PmsProductReview;

import java.util.List;

public interface PmsProductReviewService {

    PageResult<PmsProductReview> listPage(Integer pageNum, Integer pageSize, Long spuId, Integer status, Integer score);

    PmsProductReview getById(Long id);

    void add(PmsProductReview review);

    void update(PmsProductReview review);

    void delete(Long id);

    void audit(Long id, Integer status);

    void reply(Long id, String content);

    List<PmsProductReview> listBySpuId(Long spuId);

    long countBySpuId(Long spuId);
}