package com.ecommerce.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.PmsProductSpec;
import com.ecommerce.mapper.PmsProductSpecMapper;
import com.ecommerce.vo.ProductSpecVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "管理端-规格管理")
@RestController
@RequestMapping("/admin/spec")
public class AdminSpecController {

    @Autowired
    private PmsProductSpecMapper specMapper;

    @ApiOperation("获取规格列表")
    @GetMapping("/list")
    public Result<PageResult<ProductSpecVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LambdaQueryWrapper<PmsProductSpec> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(PmsProductSpec::getSpecName, keyword);
        }
        wrapper.orderByAsc(PmsProductSpec::getSort);
        
        IPage<PmsProductSpec> page = new Page<>(pageNum, pageSize);
        IPage<PmsProductSpec> resultPage = specMapper.selectPage(page, wrapper);
        
        List<ProductSpecVO> voList = resultPage.getRecords().stream().map(spec -> {
            ProductSpecVO vo = new ProductSpecVO();
            vo.setId(spec.getId());
            vo.setSpuId(spec.getSpuId());
            vo.setSpecName(spec.getSpecName());
            vo.setSpecValues(spec.getSpecValues());
            vo.setSort(spec.getSort());
            return vo;
        }).collect(Collectors.toList());
        
        return Result.ok(PageResult.of(voList, resultPage.getTotal(), pageNum, pageSize));
    }

    @ApiOperation("根据SPU ID获取规格列表")
    @GetMapping("/listBySpu/{spuId}")
    public Result<List<ProductSpecVO>> listBySpuId(@PathVariable Long spuId) {
        LambdaQueryWrapper<PmsProductSpec> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProductSpec::getSpuId, spuId);
        wrapper.orderByAsc(PmsProductSpec::getSort);
        List<PmsProductSpec> list = specMapper.selectList(wrapper);
        List<ProductSpecVO> voList = list.stream().map(spec -> {
            ProductSpecVO vo = new ProductSpecVO();
            vo.setId(spec.getId());
            vo.setSpuId(spec.getSpuId());
            vo.setSpecName(spec.getSpecName());
            vo.setSpecValues(spec.getSpecValues());
            vo.setSort(spec.getSort());
            return vo;
        }).collect(Collectors.toList());
        return Result.ok(voList);
    }

    @ApiOperation("添加规格")
    @PostMapping
    public Result<Void> add(@RequestBody PmsProductSpec spec) {
        specMapper.insert(spec);
        return Result.ok();
    }

    @ApiOperation("更新规格")
    @PutMapping
    public Result<Void> update(@RequestBody PmsProductSpec spec) {
        specMapper.updateById(spec);
        return Result.ok();
    }

    @ApiOperation("删除规格")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        specMapper.deleteById(id);
        return Result.ok();
    }
}