package com.ecommerce.service;

import com.ecommerce.dto.MenuAddDTO;
import com.ecommerce.dto.MenuUpdateDTO;
import com.ecommerce.vo.MenuVO;

import java.util.List;

public interface UmsMenuService {

    List<MenuVO> listTree();

    List<MenuVO> listTree(String name, Integer type, Integer status);

    List<MenuVO> listAll();

    void add(MenuAddDTO dto);

    void update(MenuUpdateDTO dto);

    void delete(Long id);

    List<MenuVO> getMenusByAdminId(Long adminId);

    List<String> getPermsByAdminId(Long adminId);
}
