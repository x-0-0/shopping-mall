package com.ecommerce.service;

import com.ecommerce.common.PageResult;
import com.ecommerce.dto.SpuAddDTO;
import com.ecommerce.dto.SpuQueryDTO;
import com.ecommerce.dto.SpuUpdateDTO;
import com.ecommerce.vo.SpuDetailVO;
import com.ecommerce.vo.SpuListVO;

import java.util.List;

public interface PmsProductSpuService {

    PageResult<SpuListVO> listPage(SpuQueryDTO dto, Integer pageNum, Integer pageSize);

    SpuDetailVO getDetailById(Long id);

    void add(SpuAddDTO dto);

    void update(SpuUpdateDTO dto);

    void delete(Long id);

    void onSale(Long id);

    void offSale(Long id);

    void batchImport(List<SpuAddDTO> list);

    void batchOnSale(List<Long> ids);

    void batchOffSale(List<Long> ids);
}
