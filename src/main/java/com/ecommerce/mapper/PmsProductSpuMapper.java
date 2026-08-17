package com.ecommerce.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.dto.SpuQueryDTO;
import com.ecommerce.entity.PmsProductSpu;
import com.ecommerce.vo.SpuListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PmsProductSpuMapper extends BaseMapper<PmsProductSpu> {

    IPage<SpuListVO> selectSpuList(Page<SpuListVO> page, @Param("query") SpuQueryDTO query);

    IPage<SpuListVO> selectOnSaleSpuList(Page<SpuListVO> page, @Param("query") ProductQueryDTO query);

    List<Long> selectAllSpuIds();
}
