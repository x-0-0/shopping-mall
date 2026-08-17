package com.ecommerce.service;

import com.ecommerce.vo.SkuVO;

import java.util.List;

public interface PmsProductSkuService {

    SkuVO getById(Long id);

    List<SkuVO> listBySpuId(Long spuId);

    void updateStock(Long skuId, Integer quantity);

    boolean deductStock(Long skuId, Integer quantity);

    boolean lockStock(Long skuId, Integer quantity);

    boolean unlockStock(Long skuId, Integer quantity);
    
    boolean confirmDeduction(Long skuId, Integer quantity);
}
