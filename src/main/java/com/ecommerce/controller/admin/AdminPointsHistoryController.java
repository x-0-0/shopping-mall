package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.UmsPointsHistory;
import com.ecommerce.service.UmsPointsHistoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

@Api(tags = "积分流水管理")
@RestController
@RequestMapping("/admin/points")
public class AdminPointsHistoryController {

    @Resource
    private UmsPointsHistoryService historyService;

    @ApiOperation("积分流水列表")
    @GetMapping("/history")
    public Result<PageResult<UmsPointsHistory>> list(@RequestParam Map<String, Object> params) {
        PageResult<UmsPointsHistory> result = historyService.listPage(params);
        return Result.ok(result);
    }
}