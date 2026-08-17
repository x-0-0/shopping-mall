package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.UmsUserTag;
import com.ecommerce.service.UmsUserTagService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Api(tags = "用户标签管理")
@RestController
@RequestMapping("/admin/tag")
public class AdminUserTagController {

    @Resource
    private UmsUserTagService tagService;

    @ApiOperation("标签列表")
    @GetMapping("/list")
    public Result<PageResult<UmsUserTag>> list(@RequestParam Map<String, Object> params) {
        PageResult<UmsUserTag> result = tagService.listPage(params);
        return Result.ok(result);
    }

    @ApiOperation("新增标签")
    @PostMapping
    public Result<Void> add(@RequestBody UmsUserTag tag) {
        tagService.add(tag);
        return Result.ok();
    }

    @ApiOperation("编辑标签")
    @PutMapping
    public Result<Void> update(@RequestBody UmsUserTag tag) {
        tagService.updateTag(tag);
        return Result.ok();
    }

    @ApiOperation("删除标签")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        tagService.deleteById(id);
        return Result.ok();
    }
}