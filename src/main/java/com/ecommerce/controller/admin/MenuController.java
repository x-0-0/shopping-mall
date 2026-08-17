package com.ecommerce.controller.admin;

import com.ecommerce.common.Result;
import com.ecommerce.dto.MenuAddDTO;
import com.ecommerce.dto.MenuUpdateDTO;
import com.ecommerce.service.UmsMenuService;
import com.ecommerce.vo.MenuVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "菜单管理")
@RestController
@RequestMapping("/admin/menu")
public class MenuController {

    @Autowired
    private UmsMenuService menuService;

    @ApiOperation("菜单树")
    @GetMapping("/tree")
    public Result<List<MenuVO>> tree(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        return Result.ok(menuService.listTree(name, type, status));
    }

    @ApiOperation("菜单列表")
    @GetMapping("/list")
    public Result<List<MenuVO>> list() {
        return Result.ok(menuService.listAll());
    }

    @ApiOperation("添加菜单")
    @PostMapping
    public Result<Void> add(@RequestBody MenuAddDTO dto) {
        menuService.add(dto);
        return Result.ok();
    }

    @ApiOperation("更新菜单")
    @PutMapping
    public Result<Void> update(@RequestBody MenuUpdateDTO dto) {
        menuService.update(dto);
        return Result.ok();
    }

    @ApiOperation("删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.delete(id);
        return Result.ok();
    }
}
