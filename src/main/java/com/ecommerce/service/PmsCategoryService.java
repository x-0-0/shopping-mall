package com.ecommerce.service;

import com.ecommerce.dto.CategoryAddDTO;
import com.ecommerce.dto.CategoryUpdateDTO;
import com.ecommerce.vo.CategoryTreeVO;

import java.util.List;

public interface PmsCategoryService {

    List<CategoryTreeVO> listTree();

    List<CategoryTreeVO> listTree(String keyword, Integer status);

    List<CategoryTreeVO> listAll();

    void add(CategoryAddDTO dto);

    void update(CategoryUpdateDTO dto);

    void delete(Long id);

    List<String> getCategoryPath(Long categoryId);

    List<CategoryTreeVO> getCategoryFullPath(Long categoryId);

    void updateStatus(Long id, Integer status);
}
