package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.entity.PmsProductSpec;
import com.ecommerce.mapper.PmsProductSpecMapper;
import com.ecommerce.service.PmsProductSpecService;
import com.ecommerce.vo.ProductSpecVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PmsProductSpecServiceImpl implements PmsProductSpecService {

    @Autowired
    private PmsProductSpecMapper specMapper;

    @Override
    public List<ProductSpecVO> listBySpuId(Long spuId) {
        LambdaQueryWrapper<PmsProductSpec> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProductSpec::getSpuId, spuId);
        wrapper.orderByAsc(PmsProductSpec::getSort);
        List<PmsProductSpec> specList = specMapper.selectList(wrapper);
        return specList.stream().map(spec -> {
            ProductSpecVO vo = new ProductSpecVO();
            BeanUtil.copyProperties(spec, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void addBatch(List<PmsProductSpec> list) {
        if (list != null && !list.isEmpty()) {
            for (PmsProductSpec spec : list) {
                specMapper.insert(spec);
            }
        }
    }

    @Override
    public void deleteBySpuId(Long spuId) {
        LambdaQueryWrapper<PmsProductSpec> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProductSpec::getSpuId, spuId);
        specMapper.delete(wrapper);
    }
}