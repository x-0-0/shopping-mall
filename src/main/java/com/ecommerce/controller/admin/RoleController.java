package com.ecommerce.controller.admin;

import com.ecommerce.common.PageQuery;
import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.AssignMenuDTO;
import com.ecommerce.dto.RoleAddDTO;
import com.ecommerce.dto.RoleUpdateDTO;
import com.ecommerce.service.UmsRoleService;
import com.ecommerce.vo.RoleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "角色管理")
@RestController
@RequestMapping("/admin/role")
public class RoleController {

    @Autowired
    private UmsRoleService roleService;

    @ApiOperation("角色分页列表")
    @GetMapping("/list")
    public Result<PageResult<RoleVO>> list(PageQuery pageQuery, @RequestParam(required = false) String keyword) {
        return Result.ok(roleService.listPage(pageQuery, keyword));
    }

    @ApiOperation("所有角色列表")
    @GetMapping("/all")
    public Result<List<RoleVO>> all() {
        return Result.ok(roleService.listAll());
    }

    @ApiOperation("可分配角色列表")
    @GetMapping("/assignable")
    public Result<List<RoleVO>> assignable() {
        return Result.ok(roleService.listAssignable());
    }

    @ApiOperation("添加角色")
    @PostMapping
    public Result<Void> add(@RequestBody RoleAddDTO dto) {
        roleService.add(dto);
        return Result.ok();
    }

    @ApiOperation("更新角色")
    @PutMapping
    public Result<Void> update(@RequestBody RoleUpdateDTO dto) {
        roleService.update(dto);
        return Result.ok();
    }

    @ApiOperation("删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.ok();
    }

    @ApiOperation("分配菜单权限")
    @PostMapping("/assign-menus")
    public Result<Void> assignMenus(@RequestBody AssignMenuDTO dto) {
        roleService.assignMenus(dto);
        return Result.ok();
    }

    @ApiOperation("获取角色菜单ID列表")
    @GetMapping("/{id}/menus")
    public Result<List<Long>> getMenuIds(@PathVariable Long id) {
        return Result.ok(roleService.getMenuIds(id));
    }
}
