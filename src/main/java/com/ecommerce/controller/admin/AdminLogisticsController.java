package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.OmsLogisticsCompany;
import com.ecommerce.service.OmsLogisticsCompanyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "管理端-物流管理")
@RestController
@RequestMapping("/admin/logistics")
public class AdminLogisticsController {

    @Resource
    private OmsLogisticsCompanyService logisticsCompanyService;

    @ApiOperation("物流公司列表（分页）")
    @GetMapping("/list")
    public Result<PageResult<OmsLogisticsCompany>> listPage(@RequestParam Map<String, Object> params) {
        PageResult<OmsLogisticsCompany> page = logisticsCompanyService.listPage(params);
        return Result.ok(page);
    }

    @ApiOperation("添加物流公司")
    @PostMapping
    public Result<Void> add(@RequestBody OmsLogisticsCompany company) {
        logisticsCompanyService.add(company);
        return Result.ok();
    }

    @ApiOperation("更新物流公司")
    @PutMapping
    public Result<Void> update(@RequestBody OmsLogisticsCompany company) {
        logisticsCompanyService.updateCompany(company);
        return Result.ok();
    }

    @ApiOperation("删除物流公司")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        logisticsCompanyService.deleteById(id);
        return Result.ok();
    }

    @ApiOperation("批量删除物流公司")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        logisticsCompanyService.batchDelete(ids);
        return Result.ok();
    }

    @ApiOperation("查询物流轨迹")
    @GetMapping("/track/{companyCode}/{trackingNo}")
    public Result<Map<String, Object>> getTrack(@PathVariable String companyCode, @PathVariable String trackingNo) {
        Map<String, Object> track = logisticsCompanyService.getTrack(companyCode, trackingNo);
        return Result.ok(track);
    }
}