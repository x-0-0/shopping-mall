package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.PmsBanner;
import com.ecommerce.entity.PmsDict;
import com.ecommerce.service.PmsBannerService;
import com.ecommerce.service.PmsDictService;
import com.ecommerce.service.PmsSystemConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Api(tags = "管理端-内容管理")
@RestController
@RequestMapping("/admin")
public class AdminContentController {

    @Resource
    private PmsBannerService bannerService;

    @Resource
    private PmsDictService dictService;

    @Resource
    private PmsSystemConfigService systemConfigService;

    @ApiOperation("轮播图列表")
    @GetMapping("/banner/list")
    public Result<PageResult<PmsBanner>> getBannerList(@RequestParam Map<String, Object> params) {
        return Result.ok(bannerService.listPage(params));
    }

    @ApiOperation("添加轮播图")
    @PostMapping("/banner")
    public Result<Void> addBanner(@RequestBody PmsBanner banner) {
        bannerService.save(banner);
        return Result.ok();
    }

    @ApiOperation("更新轮播图")
    @PutMapping("/banner")
    public Result<Void> updateBanner(@RequestBody PmsBanner banner) {
        bannerService.updateById(banner);
        return Result.ok();
    }

    @ApiOperation("删除轮播图")
    @DeleteMapping("/banner/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        bannerService.removeById(id);
        return Result.ok();
    }

    @ApiOperation("更新轮播图状态")
    @PutMapping("/banner/{id}/status")
    public Result<Void> updateBannerStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        bannerService.updateStatus(id, body.get("status"));
        return Result.ok();
    }

    @ApiOperation("获取系统配置")
    @GetMapping("/config")
    public Result<Map<String, Object>> getSystemConfig() {
        return Result.ok(systemConfigService.getSystemConfig());
    }

    @ApiOperation("更新系统配置")
    @PutMapping("/config")
    public Result<Void> updateSystemConfig(@RequestBody Map<String, Object> config) {
        systemConfigService.updateSystemConfig(config);
        return Result.ok();
    }

    @ApiOperation("字典列表")
    @GetMapping("/dict/list")
    public Result<PageResult<PmsDict>> getDictList(@RequestParam Map<String, Object> params) {
        return Result.ok(dictService.listPage(params));
    }

    @ApiOperation("添加字典")
    @PostMapping("/dict")
    public Result<Void> addDict(@RequestBody PmsDict dict) {
        dictService.save(dict);
        return Result.ok();
    }

    @ApiOperation("更新字典")
    @PutMapping("/dict")
    public Result<Void> updateDict(@RequestBody PmsDict dict) {
        dictService.updateById(dict);
        return Result.ok();
    }

    @ApiOperation("删除字典")
    @DeleteMapping("/dict/{id}")
    public Result<Void> deleteDict(@PathVariable Long id) {
        dictService.removeById(id);
        return Result.ok();
    }
}