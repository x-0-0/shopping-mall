package com.ecommerce.service;

import com.ecommerce.common.PageQuery;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.AssignMenuDTO;
import com.ecommerce.dto.RoleAddDTO;
import com.ecommerce.dto.RoleUpdateDTO;
import com.ecommerce.vo.RoleVO;

import java.util.List;

public interface UmsRoleService {

    List<RoleVO> listAll();

    PageResult<RoleVO> listPage(PageQuery pageQuery, String keyword);

    void add(RoleAddDTO dto);

    void update(RoleUpdateDTO dto);

    void delete(Long id);

    void assignMenus(AssignMenuDTO dto);

    List<Long> getMenuIds(Long roleId);

    List<String> getPermissions(Long adminId);

    List<RoleVO> listAssignable();
}
