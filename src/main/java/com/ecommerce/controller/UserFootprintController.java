package com.ecommerce.controller;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.service.UmsUserFootprintService;
import com.ecommerce.vo.FootprintVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/footprint")
public class UserFootprintController {

    @Resource
    private UmsUserFootprintService footprintService;

    @GetMapping("/list")
    public Result<PageResult<FootprintVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<FootprintVO> pageResult = footprintService.list(pageNum, pageSize);
        return Result.ok(pageResult);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        footprintService.delete(id);
        return Result.ok();
    }

    @DeleteMapping("/clear")
    public Result<Void> clear() {
        footprintService.clear();
        return Result.ok();
    }

    @PostMapping("/{productId}")
    public Result<Void> add(@PathVariable Long productId) {
        footprintService.addFootprint(productId);
        return Result.ok();
    }
}
