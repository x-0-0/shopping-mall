package com.ecommerce.controller.admin;

import com.ecommerce.common.Result;
import com.ecommerce.entity.UmsMemberLevel;
import com.ecommerce.service.UmsMemberLevelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "会员等级管理")
@RestController
@RequestMapping("/admin/member-level")
public class AdminMemberLevelController {

    @Resource
    private UmsMemberLevelService levelService;

    @ApiOperation("会员等级列表")
    @GetMapping("/list")
    public Result<List<UmsMemberLevel>> list() {
        List<UmsMemberLevel> list = levelService.listAll();
        return Result.ok(list);
    }

    @ApiOperation("新增会员等级")
    @PostMapping
    public Result<Void> add(@RequestBody UmsMemberLevel level) {
        levelService.add(level);
        return Result.ok();
    }

    @ApiOperation("编辑会员等级")
    @PutMapping
    public Result<Void> update(@RequestBody UmsMemberLevel level) {
        levelService.updateLevel(level);
        return Result.ok();
    }

    @ApiOperation("删除会员等级")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        levelService.deleteById(id);
        return Result.ok();
    }
}