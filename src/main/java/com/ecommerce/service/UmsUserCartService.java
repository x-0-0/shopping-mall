package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.dto.CartAddDTO;
import com.ecommerce.dto.CartUpdateDTO;
import com.ecommerce.entity.UmsUserCart;
import com.ecommerce.vo.CartListVO;
import com.ecommerce.vo.CartVO;

import java.util.List;

public interface UmsUserCartService extends IService<UmsUserCart> {

    CartListVO listCart();

    void add(CartAddDTO dto);

    void update(CartUpdateDTO dto);

    void delete(Long id);

    void deleteBatch(List<Long> ids);

    void clearCart();

    void check(Long id, boolean checked);

    void checkAll(boolean checked);

    CartVO getCartDetail(Long id);

void clearInvalidItems();
}