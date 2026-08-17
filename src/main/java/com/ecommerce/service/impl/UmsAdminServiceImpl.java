package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.common.PageQuery;
import com.ecommerce.common.PageResult;
import com.ecommerce.context.UserContext;
import com.ecommerce.dto.*;
import com.ecommerce.entity.UmsAdmin;
import com.ecommerce.entity.UmsAdminRole;
import com.ecommerce.entity.UmsRole;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.UmsAdminMapper;
import com.ecommerce.mapper.UmsAdminRoleMapper;
import com.ecommerce.mapper.UmsRoleMapper;
import com.ecommerce.service.UmsAdminService;
import com.ecommerce.service.UmsMenuService;
import com.ecommerce.service.UmsRoleService;
import com.ecommerce.utils.JwtUtil;
import com.ecommerce.utils.PasswordUtil;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.AdminInfoVO;
import com.ecommerce.vo.AdminLoginVO;
import com.ecommerce.vo.MenuVO;
import com.ecommerce.vo.RoleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UmsAdminServiceImpl implements UmsAdminService {

    @Autowired
    private UmsAdminMapper adminMapper;

    @Autowired
    private UmsRoleMapper roleMapper;

    @Autowired
    private UmsAdminRoleMapper adminRoleMapper;

    @Autowired
    private UmsRoleService roleService;

    @Autowired
    private UmsMenuService menuService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Value("${mall.redis.prefix.admin-token}")
    private String adminTokenPrefix;

    @Value("${jwt.expiration}")
    private Long expiration;

    @Override
    public AdminLoginVO login(AdminLoginDTO dto) {
        log.info("开始登录，用户名: {}", dto.getUsername());
        if (StrUtil.isBlank(dto.getUsername()) || StrUtil.isBlank(dto.getPassword())) {
            throw new BusinessException("用户名或密码不能为空");
        }

        LambdaQueryWrapper<UmsAdmin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsAdmin::getUsername, dto.getUsername());
        UmsAdmin admin = adminMapper.selectOne(wrapper);
        log.info("查询到管理员: {}", admin != null ? admin.getUsername() : "null");

        if (admin == null) {
            throw new BusinessException("用户名或密码错误");
        }

        boolean passwordValid = PasswordUtil.verifyPassword(dto.getPassword(), admin.getSalt(), admin.getPassword());
        log.info("密码验证结果: {}", passwordValid);
        if (!passwordValid) {
            throw new BusinessException("用户名或密码错误");
        }

        log.info("开始生成JWT令牌");
        try {
            String role = getAdminRole(admin.getId());
            String token = jwtUtil.generateToken(admin.getId(), admin.getUsername(), "admin", role);
            log.info("JWT令牌生成成功: {}", token.substring(0, Math.min(20, token.length())) + "...");

            String redisKey = adminTokenPrefix + admin.getId();
            log.info("存储令牌到Redis, key: {}", redisKey);
            stringRedisTemplate.opsForValue().set(redisKey, token, expiration, TimeUnit.MILLISECONDS);
            log.info("令牌存储成功");

            AdminLoginVO loginVO = new AdminLoginVO();
            loginVO.setToken(token);

            return loginVO;
        } catch (Exception e) {
            log.error("登录失败，异常: ", e);
            throw new BusinessException("登录失败: " + e.getMessage());
        }
    }

    @Override
    public void logout() {
        Long adminId = UserContext.getAdminId();
        if (adminId != null) {
            String redisKey = adminTokenPrefix + adminId;
            redisUtil.del(redisKey);
        }
    }

    @Override
    public AdminInfoVO getAdminInfo() {
        Long adminId = UserContext.getAdminId();
        if (adminId == null) {
            throw new BusinessException("未登录");
        }

        UmsAdmin admin = adminMapper.selectById(adminId);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }

        return buildAdminInfo(admin);
    }

    private AdminInfoVO buildAdminInfo(UmsAdmin admin) {
        AdminInfoVO vo = new AdminInfoVO();
        vo.setId(admin.getId());
        vo.setUsername(admin.getUsername());
        vo.setNickname(admin.getNickname());
        vo.setAvatar(admin.getAvatar());
        vo.setEmail(admin.getEmail());
        vo.setPhone(admin.getPhone());
        vo.setStatus(admin.getStatus());
        vo.setCreateTime(admin.getCreateTime());

        List<RoleVO> roles = getRolesByAdminId(admin.getId());
        vo.setRoles(roles);

        List<String> permissions = roleService.getPermissions(admin.getId());
        vo.setPermissions(permissions);

        List<MenuVO> menus = menuService.getMenusByAdminId(admin.getId());
        vo.setMenus(menus);

        return vo;
    }

    private List<RoleVO> getRolesByAdminId(Long adminId) {
        List<Long> roleIds = getRoleIds(adminId);
        log.info("getRolesByAdminId - 管理员ID: {}, 角色ID列表: {}", adminId, roleIds);
        if (roleIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<UmsRole> roleList = roleMapper.selectBatchIds(roleIds);
        log.info("getRolesByAdminId - 查询到的角色记录数: {}", roleList.size());
        List<RoleVO> result = roleList.stream().map(role -> {
            RoleVO vo = new RoleVO();
            BeanUtil.copyProperties(role, vo);
            return vo;
        }).collect(Collectors.toList());
        log.info("getRolesByAdminId - 返回的RoleVO列表大小: {}", result.size());
        return result;
    }

    @Override
    public PageResult<AdminInfoVO> listPage(PageQuery pageQuery, String username, Integer status) {
        Page<UmsAdmin> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<UmsAdmin> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(username)) {
            wrapper.and(w -> w.like(UmsAdmin::getUsername, username.trim())
                    .or().like(UmsAdmin::getNickname, username.trim()));
        }
        if (status != null) {
            wrapper.eq(UmsAdmin::getStatus, status);
        }
        wrapper.orderByDesc(UmsAdmin::getCreateTime);
        Page<UmsAdmin> pageResult = adminMapper.selectPage(page, wrapper);

        List<AdminInfoVO> voList = pageResult.getRecords().stream().map(admin -> {
            AdminInfoVO vo = new AdminInfoVO();
            vo.setId(admin.getId());
            vo.setUsername(admin.getUsername());
            vo.setNickname(admin.getNickname());
            vo.setAvatar(admin.getAvatar());
            vo.setEmail(admin.getEmail());
            vo.setPhone(admin.getPhone());
            vo.setStatus(admin.getStatus());
            vo.setCreateTime(admin.getCreateTime());
            vo.setLastLoginTime(admin.getLastLoginTime());
            List<RoleVO> roles = getRolesByAdminId(admin.getId());
            log.info("设置管理员ID: {} 的角色列表, 大小: {}", admin.getId(), roles.size());
            vo.setRoles(roles);
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(voList, pageResult.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize());
    }

    @Override
    public void add(AdminAddDTO dto) {
        LambdaQueryWrapper<UmsAdmin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsAdmin::getUsername, dto.getUsername());
        if (adminMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }

        UmsAdmin admin = new UmsAdmin();
        BeanUtil.copyProperties(dto, admin);
        admin.setPassword(PasswordUtil.encryptPassword(dto.getPassword(), null));
        if (admin.getStatus() == null) {
            admin.setStatus(1);
        }
        adminMapper.insert(admin);
    }

    @Override
    public void update(AdminUpdateDTO dto) {
        UmsAdmin admin = adminMapper.selectById(dto.getId());
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }

        UmsAdmin update = new UmsAdmin();
        BeanUtil.copyProperties(dto, update);
        
        if (StrUtil.isNotBlank(dto.getPassword())) {
            update.setPassword(PasswordUtil.encryptPassword(dto.getPassword(), admin.getSalt()));
        }
        
        adminMapper.updateById(update);
    }

    @Override
    public void resetPassword(Long id, String password) {
        UmsAdmin admin = adminMapper.selectById(id);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }
        
        admin.setPassword(PasswordUtil.encryptPassword(password, admin.getSalt()));
        adminMapper.updateById(admin);
        
        String redisKey = adminTokenPrefix + id;
        redisUtil.del(redisKey);
    }

    @Override
    public void delete(Long id) {
        UmsAdmin admin = adminMapper.selectById(id);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }
        adminMapper.deleteById(id);

        LambdaQueryWrapper<UmsAdminRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsAdminRole::getAdminId, id);
        adminRoleMapper.delete(wrapper);

        String redisKey = adminTokenPrefix + id;
        redisUtil.del(redisKey);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(AssignRoleDTO dto) {
        if (dto.getAdminId() == null) {
            throw new BusinessException("管理员ID不能为空");
        }

        UmsAdmin admin = adminMapper.selectById(dto.getAdminId());
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }

        LambdaQueryWrapper<UmsAdminRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsAdminRole::getAdminId, dto.getAdminId());
        wrapper.eq(UmsAdminRole::getDeleted, 0);
        adminRoleMapper.delete(wrapper);

        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            for (Long roleId : dto.getRoleIds()) {
                LambdaQueryWrapper<UmsAdminRole> existWrapper = new LambdaQueryWrapper<>();
                existWrapper.eq(UmsAdminRole::getAdminId, dto.getAdminId());
                existWrapper.eq(UmsAdminRole::getRoleId, roleId);
                UmsAdminRole existRole = adminRoleMapper.selectOne(existWrapper);

                if (existRole != null) {
                    existRole.setDeleted(0);
                    adminRoleMapper.updateById(existRole);
                } else {
                    UmsAdminRole adminRole = new UmsAdminRole();
                    adminRole.setAdminId(dto.getAdminId());
                    adminRole.setRoleId(roleId);
                    adminRoleMapper.insert(adminRole);
                }
            }
        }

        redisUtil.del("mall:admin:perms:" + dto.getAdminId());
        redisUtil.del("mall:admin:menus:" + dto.getAdminId());
    }

    @Override
    public List<Long> getRoleIds(Long adminId) {
        LambdaQueryWrapper<UmsAdminRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsAdminRole::getAdminId, adminId);
        wrapper.eq(UmsAdminRole::getDeleted, 0);
        List<UmsAdminRole> adminRoleList = adminRoleMapper.selectList(wrapper);
        log.info("管理员ID: {}, 查询到的角色关联记录数: {}", adminId, adminRoleList.size());
        List<Long> roleIds = adminRoleList.stream().map(UmsAdminRole::getRoleId).collect(Collectors.toList());
        log.info("角色ID列表: {}", roleIds);
        return roleIds;
    }

    private String getAdminRole(Long adminId) {
        List<Long> roleIds = getRoleIds(adminId);
        if (roleIds.isEmpty()) {
            return "普通用户";
        }
        UmsRole role = roleMapper.selectById(roleIds.get(0));
        return role != null ? role.getCode() : "普通用户";
    }
}
