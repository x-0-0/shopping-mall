package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.dto.AddressAddDTO;
import com.ecommerce.dto.AddressUpdateDTO;
import com.ecommerce.entity.UmsUserAddress;
import com.ecommerce.vo.AddressVO;

import java.util.List;

public interface UmsUserAddressService extends IService<UmsUserAddress> {

    List<AddressVO> listAddress();

    AddressVO getDetailById(Long id);

    void add(AddressAddDTO dto);

    void update(AddressUpdateDTO dto);

    void delete(Long id);

    void setDefault(Long id);
}
