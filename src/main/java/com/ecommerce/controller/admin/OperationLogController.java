package com.ecommerce.controller.admin;

import com.ecommerce.common.PageQuery;
import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.service.UmsOperationLogService;
import com.ecommerce.vo.OperationLogVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "操作日志")
@RestController
@RequestMapping("/admin/operation-log")
public class OperationLogController {

    @Autowired
    private UmsOperationLogService operationLogService;

    @ApiOperation("日志列表")
    @GetMapping("/list")
    public Result<PageResult<OperationLogVO>> list(PageQuery pageQuery) {
        return Result.ok(operationLogService.listPage(pageQuery));
    }
}
