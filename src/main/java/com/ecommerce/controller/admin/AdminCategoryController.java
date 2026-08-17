package com.ecommerce.controller.admin;

import com.ecommerce.common.Result;
import com.ecommerce.dto.CategoryAddDTO;
import com.ecommerce.dto.CategoryUpdateDTO;
import com.ecommerce.service.PmsCategoryService;
import com.ecommerce.vo.CategoryTreeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "管理端-分类管理")
@RestController
@RequestMapping("/admin/category")
public class AdminCategoryController {

    @Autowired
    private PmsCategoryService categoryService;

    @ApiOperation("分类树")
    @GetMapping("/tree")
    public Result<List<CategoryTreeVO>> tree(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.ok(categoryService.listTree(keyword, status));
    }

    @ApiOperation("全部分类列表")
    @GetMapping("/list")
    public Result<List<CategoryTreeVO>> list() {
        return Result.ok(categoryService.listAll());
    }

    @ApiOperation("添加分类")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody CategoryAddDTO dto) {
        categoryService.add(dto);
        return Result.ok();
    }

    @ApiOperation("更新分类")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CategoryUpdateDTO dto) {
        categoryService.update(dto);
        return Result.ok();
    }

    @ApiOperation("删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.ok();
    }

    @ApiOperation("获取分类路径")
    @GetMapping("/path/{id}")
    public Result<List<String>> getCategoryPath(@PathVariable Long id) {
        return Result.ok(categoryService.getCategoryPath(id));
    }

    @ApiOperation("获取分类完整路径")
    @GetMapping("/full-path/{id}")
    public Result<List<CategoryTreeVO>> getCategoryFullPath(@PathVariable Long id) {
        return Result.ok(categoryService.getCategoryFullPath(id));
    }

    @ApiOperation("更新分类状态")
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        categoryService.updateStatus(id, status);
        return Result.ok();
    }
}
