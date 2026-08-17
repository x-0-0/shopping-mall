package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.dto.MenuAddDTO;
import com.ecommerce.dto.MenuUpdateDTO;
import com.ecommerce.entity.UmsAdminRole;
import com.ecommerce.entity.UmsMenu;
import com.ecommerce.entity.UmsRoleMenu;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.UmsAdminRoleMapper;
import com.ecommerce.mapper.UmsMenuMapper;
import com.ecommerce.mapper.UmsRoleMenuMapper;
import com.ecommerce.service.UmsMenuService;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.MenuVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class UmsMenuServiceImpl implements UmsMenuService {

    @Autowired
    private UmsMenuMapper menuMapper;

    @Autowired
    private UmsRoleMenuMapper roleMenuMapper;

    @Autowired
    private UmsAdminRoleMapper adminRoleMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String ADMIN_MENUS_KEY = "mall:admin:menus:";
    private static final String ADMIN_PERMS_KEY = "mall:admin:perms:";
    private static final long MENUS_EXPIRE = 3600;

    @Override
    public List<MenuVO> listTree() {
        List<UmsMenu> menuList = getAllMenus(null, null, null);
        return buildTree(menuList);
    }

    @Override
    public List<MenuVO> listTree(String name, Integer type, Integer status) {
        List<UmsMenu> menuList = getAllMenus(name, type, status);
        return buildTree(menuList);
    }

    @Override
    public List<MenuVO> listAll() {
        List<UmsMenu> menuList = getAllMenus(null, null, null);
        return menuList.stream().map(menu -> {
            MenuVO vo = new MenuVO();
            BeanUtil.copyProperties(menu, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    private List<UmsMenu> getAllMenus(String name, Integer type, Integer status) {
        LambdaQueryWrapper<UmsMenu> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(name)) {
            wrapper.like(UmsMenu::getName, name.trim());
        }
        if (type != null) {
            wrapper.eq(UmsMenu::getType, type);
        }
        if (status != null) {
            wrapper.eq(UmsMenu::getStatus, status);
        }
        wrapper.orderByAsc(UmsMenu::getSort);
        return menuMapper.selectList(wrapper);
    }

    private List<MenuVO> buildTree(List<UmsMenu> menuList) {
        List<MenuVO> voList = menuList.stream().map(menu -> {
            MenuVO vo = new MenuVO();
            BeanUtil.copyProperties(menu, vo);
            return vo;
        }).collect(Collectors.toList());

        Map<Long, List<MenuVO>> childrenMap = voList.stream()
                .filter(menu -> menu.getParentId() != null && menu.getParentId() != 0)
                .collect(Collectors.groupingBy(MenuVO::getParentId));

        List<MenuVO> rootMenus = new ArrayList<>();
        for (MenuVO menu : voList) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                fillChildren(menu, childrenMap);
                rootMenus.add(menu);
            }
        }
        return rootMenus;
    }

    private void fillChildren(MenuVO menu, Map<Long, List<MenuVO>> childrenMap) {
        List<MenuVO> children = childrenMap.get(menu.getId());
        if (children != null && !children.isEmpty()) {
            children.sort((a, b) -> {
                int sortA = a.getSort() != null ? a.getSort() : 0;
                int sortB = b.getSort() != null ? b.getSort() : 0;
                return sortA - sortB;
            });
            menu.setChildren(children);
            for (MenuVO child : children) {
                fillChildren(child, childrenMap);
            }
        }
    }

    @Override
    public void add(MenuAddDTO dto) {
        UmsMenu menu = new UmsMenu();
        BeanUtil.copyProperties(dto, menu);
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        if (menu.getSort() == null) {
            menu.setSort(0);
        }
        if (menu.getStatus() == null) {
            menu.setStatus(1);
        }
        if (menu.getVisible() == null) {
            menu.setVisible(1);
        }
        menuMapper.insert(menu);
        clearAllAdminMenusCache();
        clearAllAdminPermsCache();
    }

    @Override
    public void update(MenuUpdateDTO dto) {
        UmsMenu menu = menuMapper.selectById(dto.getId());
        if (menu == null) {
            throw new BusinessException("菜单不存在");
        }

        UmsMenu update = new UmsMenu();
        BeanUtil.copyProperties(dto, update);
        menuMapper.updateById(update);
        clearAllAdminMenusCache();
        clearAllAdminPermsCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        UmsMenu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException("菜单不存在");
        }

        List<Long> childIds = getAllChildIds(id);
        childIds.add(id);

        for (Long menuId : childIds) {
            menuMapper.deleteById(menuId);

            LambdaQueryWrapper<UmsRoleMenu> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UmsRoleMenu::getMenuId, menuId);
            roleMenuMapper.delete(wrapper);
        }

        clearAllAdminMenusCache();
        clearAllAdminPermsCache();
    }

    private List<Long> getAllChildIds(Long parentId) {
        List<Long> result = new ArrayList<>();
        LambdaQueryWrapper<UmsMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsMenu::getParentId, parentId);
        List<UmsMenu> children = menuMapper.selectList(wrapper);
        for (UmsMenu child : children) {
            result.add(child.getId());
            result.addAll(getAllChildIds(child.getId()));
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<MenuVO> getMenusByAdminId(Long adminId) {
        String cacheKey = ADMIN_MENUS_KEY + adminId;
        Object cacheObj = redisUtil.get(cacheKey);
        if (cacheObj != null) {
            String jsonStr = JSON.toJSONString(cacheObj);
            return JSON.parseArray(jsonStr, MenuVO.class);
        }

        List<MenuVO> menus = getMenusFromDb(adminId);
        redisUtil.set(cacheKey, menus, MENUS_EXPIRE, TimeUnit.SECONDS);
        return menus;
    }

    private List<MenuVO> getMenusFromDb(Long adminId) {
        LambdaQueryWrapper<UmsAdminRole> adminRoleWrapper = new LambdaQueryWrapper<>();
        adminRoleWrapper.eq(UmsAdminRole::getAdminId, adminId);
        List<UmsAdminRole> adminRoleList = adminRoleMapper.selectList(adminRoleWrapper);

        if (adminRoleList.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> roleIds = adminRoleList.stream()
                .map(UmsAdminRole::getRoleId)
                .collect(Collectors.toList());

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
        menuWrapper.eq(UmsMenu::getStatus, 1);
        menuWrapper.orderByAsc(UmsMenu::getSort);
        List<UmsMenu> menuList = menuMapper.selectList(menuWrapper);

        return buildTree(menuList);
    }

    @Override
    public List<String> getPermsByAdminId(Long adminId) {
        List<MenuVO> menus = getMenusByAdminId(adminId);
        return extractPerms(menus);
    }

    private List<String> extractPerms(List<MenuVO> menus) {
        List<String> perms = new ArrayList<>();
        if (menus == null || menus.isEmpty()) {
            return perms;
        }
        for (MenuVO menu : menus) {
            if (menu.getPerms() != null && !menu.getPerms().isEmpty()) {
                perms.add(menu.getPerms());
            }
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                perms.addAll(extractPerms(menu.getChildren()));
            }
        }
        return perms.stream().distinct().collect(Collectors.toList());
    }

    private void clearAllAdminMenusCache() {
        try {
            Set<String> keys = redisTemplate.keys(ADMIN_MENUS_KEY + "*");
            if (keys != null && !keys.isEmpty()) {
                redisUtil.del(keys);
            }
        } catch (Exception ignored) {
        }
    }

    private void clearAllAdminPermsCache() {
        try {
            Set<String> keys = redisTemplate.keys(ADMIN_PERMS_KEY + "*");
            if (keys != null && !keys.isEmpty()) {
                redisUtil.del(keys);
            }
        } catch (Exception ignored) {
        }
    }
}
