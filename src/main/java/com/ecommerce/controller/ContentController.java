package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.PmsBanner;
import com.ecommerce.service.PmsBannerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "C端-内容接口")
@RestController
@RequestMapping("/content")
public class ContentController {

    @Resource
    private PmsBannerService bannerService;

    @ApiOperation("获取轮播图列表")
    @GetMapping("/banner/list")
    public Result<List<PmsBanner>> getBannerList() {
        return Result.ok(bannerService.listActive());
    }
}