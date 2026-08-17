package com.ecommerce.controller.admin;

import com.ecommerce.common.PageQuery;
import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.*;
import com.ecommerce.service.UmsAdminService;
import com.ecommerce.vo.AdminInfoVO;
import com.ecommerce.vo.AdminLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "管理员管理")
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UmsAdminService adminService;

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<AdminLoginVO> login(@RequestBody AdminLoginDTO dto) {
        return Result.ok(adminService.login(dto));
    }

    @ApiOperation("登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        adminService.logout();
        return Result.ok();
    }

    @ApiOperation("获取管理员信息")
    @GetMapping("/info")
    public Result<AdminInfoVO> getAdminInfo() {
        return Result.ok(adminService.getAdminInfo());
    }

    @ApiOperation("管理员列表")
    @GetMapping("/list")
    public Result<PageResult<AdminInfoVO>> list(PageQuery pageQuery, 
            @RequestParam(required = false) String username, 
            @RequestParam(required = false) Integer status) {
        return Result.ok(adminService.listPage(pageQuery, username, status));
    }

    @ApiOperation("添加管理员")
    @PostMapping
    public Result<Void> add(@RequestBody AdminAddDTO dto) {
        adminService.add(dto);
        return Result.ok();
    }

    @ApiOperation("更新管理员")
    @PutMapping
    public Result<Void> update(@RequestBody AdminUpdateDTO dto) {
        adminService.update(dto);
        return Result.ok();
    }

    @ApiOperation("删除管理员")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminService.delete(id);
        return Result.ok();
    }

    @ApiOperation("分配角色")
    @PostMapping("/assign-roles")
    public Result<Void> assignRoles(@RequestBody AssignRoleDTO dto) {
        adminService.assignRoles(dto);
        return Result.ok();
    }

    @ApiOperation("获取管理员角色ID列表")
    @GetMapping("/{id}/roles")
    public Result<List<Long>> getRoleIds(@PathVariable Long id) {
        return Result.ok(adminService.getRoleIds(id));
    }

    @ApiOperation("重置密码")
    @PostMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody ResetPasswordDTO dto) {
        adminService.resetPassword(id, dto.getPassword());
        return Result.ok();
    }
}
