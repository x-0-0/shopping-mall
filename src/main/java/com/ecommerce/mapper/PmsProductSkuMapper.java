package com.ecommerce.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.PmsProductSku;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PmsProductSkuMapper extends BaseMapper<PmsProductSku> {

    List<PmsProductSku> selectBySpuId(@Param("spuId") Long spuId);

    int updateStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    int decreaseStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    int lockStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    int unlockStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    int confirmDeduction(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);
}
