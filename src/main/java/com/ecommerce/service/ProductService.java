package com.ecommerce.service;

import com.ecommerce.common.PageResult;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.vo.CategoryTreeVO;
import com.ecommerce.vo.ProductDetailVO;
import com.ecommerce.vo.SpuListVO;

import java.util.List;

public interface ProductService {

    PageResult<SpuListVO> search(ProductQueryDTO dto, Integer pageNum, Integer pageSize);

    ProductDetailVO getDetail(Long productId);

    void incrementViewCount(Long productId);

    void incrementSaleCount(Long productId, Integer count);

    List<CategoryTreeVO> listCategoryTree();
}
