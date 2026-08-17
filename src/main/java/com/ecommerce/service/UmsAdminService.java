package com.ecommerce.service;

import com.ecommerce.common.PageQuery;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.*;
import com.ecommerce.vo.AdminInfoVO;
import com.ecommerce.vo.AdminLoginVO;

import java.util.List;

public interface UmsAdminService {

    AdminLoginVO login(AdminLoginDTO dto);

    void logout();

    AdminInfoVO getAdminInfo();

    PageResult<AdminInfoVO> listPage(PageQuery pageQuery, String username, Integer status);

    void add(AdminAddDTO dto);

    void update(AdminUpdateDTO dto);

    void delete(Long id);

    void assignRoles(AssignRoleDTO dto);

    List<Long> getRoleIds(Long adminId);

    void resetPassword(Long id, String password);
}
