package com.ecommerce.service;

import com.ecommerce.common.PageResult;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.dto.SkuStockDTO;
import com.ecommerce.dto.SpuAddDTO;
import com.ecommerce.dto.SpuQueryDTO;
import com.ecommerce.dto.SpuUpdateDTO;
import com.ecommerce.vo.ProductDetailVO;
import com.ecommerce.vo.SkuVO;
import com.ecommerce.vo.SpuDetailVO;
import com.ecommerce.vo.SpuListVO;

import java.util.List;

public interface PmsProductService {

    PageResult<SpuListVO> listPage(SpuQueryDTO dto, Integer pageNum, Integer pageSize);

    SpuDetailVO getDetail(Long id);

    void addSpu(SpuAddDTO dto);

    void updateSpu(SpuUpdateDTO dto);

    void deleteSpu(Long id);

    void onSale(Long id);

    void offSale(Long id);

    void adjustStock(SkuStockDTO dto);

    void batchOnSale(List<Long> ids);

    void batchOffSale(List<Long> ids);

    ProductDetailVO getProductDetail(Long spuId);

    PageResult<SpuListVO> listProducts(ProductQueryDTO dto, Integer pageNum, Integer pageSize);

    SkuVO getSkuInfo(Long skuId);

    void incrementViewCount(Long spuId);

    void incrementSaleCount(Long spuId, Integer count);

    void initBloomFilter();

    byte[] exportProducts(SpuQueryDTO dto);
}
