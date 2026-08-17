package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.PromotionAddDTO;
import com.ecommerce.service.SmsPromotionService;
import com.ecommerce.vo.PromotionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@Api(tags = "管理端-营销活动管理")
@RestController
@RequestMapping("/admin/promotion")
public class AdminPromotionController {

    @Resource
    private SmsPromotionService promotionService;

    @ApiOperation("营销活动分页列表")
    @GetMapping("/list")
    public Result<PageResult<PromotionVO>> listPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        return Result.ok(promotionService.listPage(pageNum, pageSize, name, type, status));
    }

    @ApiOperation("营销活动详情")
    @GetMapping("/{id}")
    public Result<PromotionVO> getDetail(@PathVariable Long id) {
        return Result.ok(promotionService.getDetail(id));
    }

    @ApiOperation("添加营销活动")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody PromotionAddDTO dto) {
        promotionService.add(dto);
        return Result.ok();
    }

    @ApiOperation("更新营销活动")
    @PutMapping
    public Result<Void> update(@RequestBody PromotionAddDTO dto) {
        promotionService.update(dto);
        return Result.ok();
    }

    @ApiOperation("删除营销活动")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        promotionService.delete(id);
        return Result.ok();
    }

    @ApiOperation("刷新活动缓存")
    @PostMapping("/cache")
    public Result<Void> cachePromotions() {
        promotionService.cachePromotions();
        return Result.ok();
    }
}
