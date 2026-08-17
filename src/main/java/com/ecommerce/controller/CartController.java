package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.dto.CartAddDTO;
import com.ecommerce.dto.CartUpdateDTO;
import com.ecommerce.service.UmsUserCartService;
import com.ecommerce.vo.CartListVO;
import com.ecommerce.vo.CartVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@Api(tags = "购物车接口")
@RestController
@RequestMapping("/cart")
public class CartController {

    @Resource
    private UmsUserCartService cartService;

    @ApiOperation("获取购物车列表")
    @GetMapping("/list")
    public Result<CartListVO> list() {
        CartListVO vo = cartService.listCart();
        return Result.ok(vo);
    }

    @ApiOperation("获取购物车项详情")
    @GetMapping("/{id}")
    public Result<CartVO> getDetail(@PathVariable Long id) {
        CartVO vo = cartService.getCartDetail(id);
        return Result.ok(vo);
    }

    @ApiOperation("添加商品到购物车")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody CartAddDTO dto) {
        cartService.add(dto);
        return Result.ok();
    }

    @ApiOperation("更新购物车项数量")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CartUpdateDTO dto) {
        cartService.update(dto);
        return Result.ok();
    }

    @ApiOperation("删除购物车项")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cartService.delete(id);
        return Result.ok();
    }

    @ApiOperation("批量删除购物车项")
    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        cartService.deleteBatch(ids);
        return Result.ok();
    }

    @ApiOperation("清空购物车")
    @DeleteMapping("/clear")
    public Result<Void> clear() {
        cartService.clearCart();
        return Result.ok();
    }

    @ApiOperation("选中/取消选中购物车项")
    @PutMapping("/{id}/check")
    public Result<Void> check(@PathVariable Long id, @RequestParam boolean checked) {
        cartService.check(id, checked);
        return Result.ok();
    }

    @ApiOperation("全选/取消全选")
    @PutMapping("/checkAll")
    public Result<Void> checkAll(@RequestParam boolean checked) {
        cartService.checkAll(checked);
        return Result.ok();
    }

    @ApiOperation("清空失效商品")
    @DeleteMapping("/clear/invalid")
    public Result<Void> clearInvalid() {
        cartService.clearInvalidItems();
        return Result.ok();
    }
}