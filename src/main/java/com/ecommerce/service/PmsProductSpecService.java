package com.ecommerce.service;

import com.ecommerce.entity.PmsProductSpec;
import com.ecommerce.vo.ProductSpecVO;

import java.util.List;

public interface PmsProductSpecService {

    List<ProductSpecVO> listBySpuId(Long spuId);

    void addBatch(List<PmsProductSpec> list);

    void deleteBySpuId(Long spuId);
}
