package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.common.PageQuery;
import com.ecommerce.common.PageResult;
import com.ecommerce.context.UserContext;
import com.ecommerce.dto.AssignMenuDTO;
import com.ecommerce.dto.RoleAddDTO;
import com.ecommerce.dto.RoleUpdateDTO;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.*;
import com.ecommerce.service.UmsRoleService;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.RoleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class UmsRoleServiceImpl implements UmsRoleService {

    @Autowired
    private UmsRoleMapper roleMapper;

    @Autowired
    private UmsRoleMenuMapper roleMenuMapper;

    @Autowired
    private UmsAdminRoleMapper adminRoleMapper;

    @Autowired
    private UmsMenuMapper menuMapper;

    @Autowired
    private RedisUtil redisUtil;

    private static final String ADMIN_PERMS_KEY = "mall:admin:perms:";
    private static final long PERMS_EXPIRE = 3600;

    @Override
    public List<RoleVO> listAll() {
        LambdaQueryWrapper<UmsRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsRole::getStatus, 1);
        wrapper.orderByAsc(UmsRole::getSort);
        List<UmsRole> roleList = roleMapper.selectList(wrapper);
        return roleList.stream().map(role -> {
            RoleVO vo = new RoleVO();
            BeanUtil.copyProperties(role, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public PageResult<RoleVO> listPage(PageQuery pageQuery, String keyword) {
        Page<UmsRole> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        QueryWrapper<UmsRole> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like("name", keyword)
                    .or().like("code", keyword);
        }
        wrapper.orderByAsc("sort");
        Page<UmsRole> pageResult = roleMapper.selectPage(page, wrapper);

        List<RoleVO> voList = pageResult.getRecords().stream().map(role -> {
            RoleVO vo = new RoleVO();
            BeanUtil.copyProperties(role, vo);
            LambdaQueryWrapper<UmsRoleMenu> menuWrapper = new LambdaQueryWrapper<>();
            menuWrapper.eq(UmsRoleMenu::getRoleId, role.getId());
            vo.setMenuCount(roleMenuMapper.selectCount(menuWrapper).intValue());
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(voList, pageResult.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize());
    }

    @Override
    public void add(RoleAddDTO dto) {
        LambdaQueryWrapper<UmsRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsRole::getCode, dto.getCode());
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("角色编码已存在");
        }

        UmsRole role = new UmsRole();
        BeanUtil.copyProperties(dto, role);
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        if (role.getSort() == null) {
            role.setSort(0);
        }
        roleMapper.insert(role);
    }

    @Override
    public void update(RoleUpdateDTO dto) {
        UmsRole role = roleMapper.selectById(dto.getId());
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        UmsRole update = new UmsRole();
        BeanUtil.copyProperties(dto, update);
        roleMapper.updateById(update);

        clearAdminPermsCacheByRoleId(dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        UmsRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        roleMapper.deleteById(id);

        LambdaQueryWrapper<UmsRoleMenu> roleMenuWrapper = new LambdaQueryWrapper<>();
        roleMenuWrapper.eq(UmsRoleMenu::getRoleId, id);
        roleMenuMapper.delete(roleMenuWrapper);

        LambdaQueryWrapper<UmsAdminRole> adminRoleWrapper = new LambdaQueryWrapper<>();
        adminRoleWrapper.eq(UmsAdminRole::getRoleId, id);
        List<UmsAdminRole> adminRoleList = adminRoleMapper.selectList(adminRoleWrapper);
        adminRoleMapper.delete(adminRoleWrapper);

        for (UmsAdminRole adminRole : adminRoleList) {
            redisUtil.del(ADMIN_PERMS_KEY + adminRole.getAdminId());
            redisUtil.del("mall:admin:menus:" + adminRole.getAdminId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(AssignMenuDTO dto) {
        if (dto.getRoleId() == null) {
            throw new BusinessException("角色ID不能为空");
        }

        UmsRole role = roleMapper.selectById(dto.getRoleId());
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        LambdaQueryWrapper<UmsRoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsRoleMenu::getRoleId, dto.getRoleId());
        roleMenuMapper.delete(wrapper);

        if (dto.getMenuIds() != null && !dto.getMenuIds().isEmpty()) {
            for (Long menuId : dto.getMenuIds()) {
                UmsRoleMenu roleMenu = new UmsRoleMenu();
                roleMenu.setRoleId(dto.getRoleId());
                roleMenu.setMenuId(menuId);
                roleMenuMapper.insert(roleMenu);
            }
        }

        clearAdminPermsCacheByRoleId(dto.getRoleId());
    }

    private void clearAdminPermsCacheByRoleId(Long roleId) {
        LambdaQueryWrapper<UmsAdminRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsAdminRole::getRoleId, roleId);
        List<UmsAdminRole> adminRoleList = adminRoleMapper.selectList(wrapper);
        for (UmsAdminRole adminRole : adminRoleList) {
            redisUtil.del(ADMIN_PERMS_KEY + adminRole.getAdminId());
            redisUtil.del("mall:admin:menus:" + adminRole.getAdminId());
        }
    }

    @Override
    public List<Long> getMenuIds(Long roleId) {
        LambdaQueryWrapper<UmsRoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsRoleMenu::getRoleId, roleId);
        List<UmsRoleMenu> roleMenuList = roleMenuMapper.selectList(wrapper);
        return roleMenuList.stream().map(UmsRoleMenu::getMenuId).collect(Collectors.toList());
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> getPermissions(Long adminId) {
        String cacheKey = ADMIN_PERMS_KEY + adminId;
        Object cacheObj = redisUtil.get(cacheKey);
        if (cacheObj != null) {
            String jsonStr = JSON.toJSONString(cacheObj);
            return JSON.parseArray(jsonStr, String.class);
        }

        List<String> perms = getPermsFromDb(adminId);
        redisUtil.set(cacheKey, perms, PERMS_EXPIRE, TimeUnit.SECONDS);
        return perms;
    }

    private List<String> getPermsFromDb(Long adminId) {
        LambdaQueryWrapper<UmsAdminRole> adminRoleWrapper = new LambdaQueryWrapper<>();
        adminRoleWrapper.eq(UmsAdminRole::getAdminId, adminId);
        List<UmsAdminRole> adminRoleList = adminRoleMapper.selectList(adminRoleWrapper);

        if (adminRoleList.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> roleIds = adminRoleList.stream()
                .map(UmsAdminRole::getRoleId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<UmsRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.in(UmsRole::getId, roleIds);
        roleWrapper.eq(UmsRole::getCode, "admin");
        if (roleMapper.selectCount(roleWrapper) > 0) {
            List<String> allPerms = new ArrayList<>();
            allPerms.add("*");
            return allPerms;
        }

        LambdaQueryWrapper<UmsRoleMenu> roleMenuWrapper = new LambdaQueryWrapper<>();
        roleMenuWrapper.in(UmsRoleMenu::getRoleId, roleIds);
        List<UmsRoleMenu> roleMenuList = roleMenuMapper.selectList(roleMenuWrapper);

        if (roleMenuList.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> menuIds = roleMenuList.stream()
                .map(UmsRoleMenu::getMenuId)
                .distinct()
                .collect(Collectors.toList());

        LambdaQueryWrapper<UmsMenu> menuWrapper = new LambdaQueryWrapper<>();
        menuWrapper.in(UmsMenu::getId, menuIds);
        menuWrapper.isNotNull(UmsMenu::getPerms);
        menuWrapper.ne(UmsMenu::getPerms, "");
        List<UmsMenu> menuList = menuMapper.selectList(menuWrapper);

        return menuList.stream()
                .map(UmsMenu::getPerms)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<RoleVO> listAssignable() {
        Long currentAdminId = UserContext.getAdminId();
        if (currentAdminId == null) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<UmsAdminRole> adminRoleWrapper = new LambdaQueryWrapper<>();
        adminRoleWrapper.eq(UmsAdminRole::getAdminId, currentAdminId);
        List<UmsAdminRole> adminRoleList = adminRoleMapper.selectList(adminRoleWrapper);

        if (adminRoleList.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> roleIds = adminRoleList.stream()
                .map(UmsAdminRole::getRoleId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<UmsRole> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.in(UmsRole::getId, roleIds);
        roleWrapper.eq(UmsRole::getCode, "admin");
        if (roleMapper.selectCount(roleWrapper) > 0) {
            return listAll();
        }

        LambdaQueryWrapper<UmsRole> operationWrapper = new LambdaQueryWrapper<>();
        operationWrapper.in(UmsRole::getId, roleIds);
        operationWrapper.eq(UmsRole::getCode, "operation");
        if (roleMapper.selectCount(operationWrapper) > 0) {
            LambdaQueryWrapper<UmsRole> businessWrapper = new LambdaQueryWrapper<>();
            businessWrapper.eq(UmsRole::getStatus, 1);
            businessWrapper.in(UmsRole::getCode, "goods", "order", "finance");
            businessWrapper.orderByAsc(UmsRole::getSort);
            List<UmsRole> roleList = roleMapper.selectList(businessWrapper);
            return roleList.stream().map(role -> {
                RoleVO vo = new RoleVO();
                BeanUtil.copyProperties(role, vo);
                return vo;
            }).collect(Collectors.toList());
        }

        LambdaQueryWrapper<UmsRole> currentRolesWrapper = new LambdaQueryWrapper<>();
        currentRolesWrapper.in(UmsRole::getId, roleIds);
        currentRolesWrapper.eq(UmsRole::getStatus, 1);
        currentRolesWrapper.orderByAsc(UmsRole::getSort);
        List<UmsRole> roleList = roleMapper.selectList(currentRolesWrapper);
        return roleList.stream().map(role -> {
            RoleVO vo = new RoleVO();
            BeanUtil.copyProperties(role, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}
