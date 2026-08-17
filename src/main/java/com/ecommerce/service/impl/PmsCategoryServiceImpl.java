package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.dto.CategoryAddDTO;
import com.ecommerce.dto.CategoryUpdateDTO;
import com.ecommerce.entity.PmsCategory;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.PmsCategoryMapper;
import com.ecommerce.service.PmsCategoryService;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.CategoryTreeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class PmsCategoryServiceImpl implements PmsCategoryService {

    @Autowired
    private PmsCategoryMapper categoryMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Value("${mall.redis.prefix.category-tree:mall:category:tree}")
    private String categoryTreeKey;

    @Value("${mall.cache.category-expire:86400}")
    private long categoryExpire;

    @Override
    @SuppressWarnings("unchecked")
    public List<CategoryTreeVO> listTree() {
        return listTree(null, null);
    }

    @Override
    public List<CategoryTreeVO> listTree(String keyword, Integer status) {
        return buildTree(getCategoriesWithFilter(keyword, status));
    }

    @Override
    public List<CategoryTreeVO> listAll() {
        List<PmsCategory> categoryList = getAllCategories();
        return categoryList.stream().map(category -> {
            CategoryTreeVO vo = new CategoryTreeVO();
            BeanUtil.copyProperties(category, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    private List<PmsCategory> getAllCategories() {
        LambdaQueryWrapper<PmsCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(PmsCategory::getSort);
        return categoryMapper.selectList(wrapper);
    }

    private List<PmsCategory> getCategoriesWithFilter(String keyword, Integer status) {
        LambdaQueryWrapper<PmsCategory> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(PmsCategory::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(PmsCategory::getStatus, status);
        }
        wrapper.orderByAsc(PmsCategory::getSort);
        return categoryMapper.selectList(wrapper);
    }

    private List<CategoryTreeVO> buildTree(List<PmsCategory> categoryList) {
        List<CategoryTreeVO> voList = categoryList.stream().map(category -> {
            CategoryTreeVO vo = new CategoryTreeVO();
            BeanUtil.copyProperties(category, vo);
            return vo;
        }).collect(Collectors.toList());

        Map<Long, CategoryTreeVO> voMap = voList.stream()
                .collect(Collectors.toMap(CategoryTreeVO::getId, vo -> vo));

        Map<Long, List<CategoryTreeVO>> childrenMap = voList.stream()
                .filter(vo -> vo.getParentId() != null && vo.getParentId() != 0)
                .collect(Collectors.groupingBy(CategoryTreeVO::getParentId));

        List<CategoryTreeVO> rootList = new ArrayList<>();
        for (CategoryTreeVO vo : voList) {
            if (vo.getParentId() == null || vo.getParentId() == 0 || voMap.get(vo.getParentId()) == null) {
                fillChildren(vo, childrenMap);
                rootList.add(vo);
            }
        }
        return rootList;
    }

    private void fillChildren(CategoryTreeVO parent, Map<Long, List<CategoryTreeVO>> childrenMap) {
        List<CategoryTreeVO> children = childrenMap.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            children.sort((a, b) -> {
                int sortA = a.getSort() != null ? a.getSort() : 0;
                int sortB = b.getSort() != null ? b.getSort() : 0;
                return sortA - sortB;
            });
            parent.setChildren(children);
            for (CategoryTreeVO child : children) {
                fillChildren(child, childrenMap);
            }
        }
    }

    @Override
    public void add(CategoryAddDTO dto) {
        PmsCategory category = new PmsCategory();
        BeanUtil.copyProperties(dto, category);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getLevel() == null) {
            category.setLevel(1);
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        categoryMapper.insert(category);
        clearCategoryCache();
    }

    @Override
    public void update(CategoryUpdateDTO dto) {
        PmsCategory category = categoryMapper.selectById(dto.getId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        PmsCategory update = new PmsCategory();
        BeanUtil.copyProperties(dto, update);
        categoryMapper.updateById(update);
        clearCategoryCache();
    }

    @Override
    public void delete(Long id) {
        PmsCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        List<Long> childIds = getAllChildIds(id);
        childIds.add(id);
        for (Long categoryId : childIds) {
            categoryMapper.deleteById(categoryId);
        }
        clearCategoryCache();
    }

    private List<Long> getAllChildIds(Long parentId) {
        List<Long> result = new ArrayList<>();
        LambdaQueryWrapper<PmsCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsCategory::getParentId, parentId);
        List<PmsCategory> children = categoryMapper.selectList(wrapper);
        for (PmsCategory child : children) {
            result.add(child.getId());
            result.addAll(getAllChildIds(child.getId()));
        }
        return result;
    }

    @Override
    public List<String> getCategoryPath(Long categoryId) {
        List<String> path = new ArrayList<>();
        buildCategoryPath(categoryId, path);
        return path;
    }

    private void buildCategoryPath(Long categoryId, List<String> path) {
        if (categoryId == null || categoryId == 0) {
            return;
        }
        PmsCategory category = categoryMapper.selectById(categoryId);
        if (category == null) {
            return;
        }
        buildCategoryPath(category.getParentId(), path);
        path.add(category.getName());
    }

    @Override
    public List<CategoryTreeVO> getCategoryFullPath(Long categoryId) {
        List<CategoryTreeVO> path = new ArrayList<>();
        buildCategoryFullPath(categoryId, path);
        return path;
    }

    private void buildCategoryFullPath(Long categoryId, List<CategoryTreeVO> path) {
        if (categoryId == null || categoryId == 0) {
            return;
        }
        PmsCategory category = categoryMapper.selectById(categoryId);
        if (category == null) {
            return;
        }
        buildCategoryFullPath(category.getParentId(), path);
        CategoryTreeVO vo = new CategoryTreeVO();
        BeanUtil.copyProperties(category, vo);
        path.add(vo);
    }

    private void clearCategoryCache() {
        redisUtil.del(categoryTreeKey);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        PmsCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        PmsCategory update = new PmsCategory();
        update.setId(id);
        update.setStatus(status);
        categoryMapper.updateById(update);
        clearCategoryCache();
    }
}
