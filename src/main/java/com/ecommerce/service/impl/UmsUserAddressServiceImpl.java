package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.dto.AddressAddDTO;
import com.ecommerce.dto.AddressUpdateDTO;
import com.ecommerce.entity.UmsUserAddress;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.UmsUserAddressMapper;
import com.ecommerce.service.UmsUserAddressService;
import com.ecommerce.context.UserContext;
import com.ecommerce.vo.AddressVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UmsUserAddressServiceImpl extends ServiceImpl<UmsUserAddressMapper, UmsUserAddress> implements UmsUserAddressService {

    @Override
    public List<AddressVO> listAddress() {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<UmsUserAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUserAddress::getUserId, userId)
                .orderByDesc(UmsUserAddress::getIsDefault)
                .orderByDesc(UmsUserAddress::getCreateTime);
        List<UmsUserAddress> list = list(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public AddressVO getDetailById(Long id) {
        Long userId = UserContext.getUserId();
        UmsUserAddress address = getById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        return convertToVO(address);
    }

    private AddressVO convertToVO(UmsUserAddress address) {
        AddressVO vo = new AddressVO();
        vo.setId(address.getId());
        vo.setUserId(address.getUserId());
        vo.setName(address.getReceiverName());
        vo.setPhone(address.getReceiverPhone());
        vo.setProvince(address.getProvince());
        vo.setCity(address.getCity());
        vo.setDistrict(address.getDistrict());
        vo.setDetail(address.getDetailAddress());
        vo.setIsDefault(address.getIsDefault() != null && address.getIsDefault() == 1);
        vo.setCreateTime(address.getCreateTime());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(AddressAddDTO dto) {
        Long userId = UserContext.getUserId();
        Integer isDefault = dto.getIsDefault() != null && dto.getIsDefault() ? 1 : 0;
        if (isDefault == 1) {
            LambdaUpdateWrapper<UmsUserAddress> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(UmsUserAddress::getUserId, userId)
                    .eq(UmsUserAddress::getIsDefault, 1)
                    .set(UmsUserAddress::getIsDefault, 0);
            update(updateWrapper);
        }
        UmsUserAddress address = new UmsUserAddress();
        address.setUserId(userId);
        address.setReceiverName(dto.getName());
        address.setReceiverPhone(dto.getPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetailAddress(dto.getDetail());
        address.setIsDefault(isDefault);
        save(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(AddressUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        UmsUserAddress address = getById(dto.getId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            LambdaUpdateWrapper<UmsUserAddress> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(UmsUserAddress::getUserId, userId)
                    .eq(UmsUserAddress::getIsDefault, 1)
                    .ne(UmsUserAddress::getId, dto.getId())
                    .set(UmsUserAddress::getIsDefault, 0);
            update(updateWrapper);
        }
        UmsUserAddress updateEntity = new UmsUserAddress();
        updateEntity.setId(dto.getId());
        if (dto.getName() != null) updateEntity.setReceiverName(dto.getName());
        if (dto.getPhone() != null) updateEntity.setReceiverPhone(dto.getPhone());
        if (dto.getProvince() != null) updateEntity.setProvince(dto.getProvince());
        if (dto.getCity() != null) updateEntity.setCity(dto.getCity());
        if (dto.getDistrict() != null) updateEntity.setDistrict(dto.getDistrict());
        if (dto.getDetail() != null) updateEntity.setDetailAddress(dto.getDetail());
        if (dto.getIsDefault() != null) updateEntity.setIsDefault(dto.getIsDefault() ? 1 : 0);
        updateById(updateEntity);
    }

    @Override
    public void delete(Long id) {
        Long userId = UserContext.getUserId();
        UmsUserAddress address = getById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        Long userId = UserContext.getUserId();
        UmsUserAddress address = getById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        LambdaUpdateWrapper<UmsUserAddress> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UmsUserAddress::getUserId, userId)
                .eq(UmsUserAddress::getIsDefault, 1)
                .ne(UmsUserAddress::getId, id)
                .set(UmsUserAddress::getIsDefault, 0);
        update(updateWrapper);
        UmsUserAddress updateEntity = new UmsUserAddress();
        updateEntity.setId(id);
        updateEntity.setIsDefault(1);
        updateById(updateEntity);
    }
}
