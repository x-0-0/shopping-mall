package com.ecommerce.controller;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.service.UmsUserFavoriteService;
import com.ecommerce.vo.FavoriteVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/favorite")
public class UserFavoriteController {

    @Resource
    private UmsUserFavoriteService favoriteService;

    @GetMapping("/list")
    public Result<PageResult<FavoriteVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<FavoriteVO> pageResult = favoriteService.list(pageNum, pageSize);
        return Result.ok(pageResult);
    }

    @PostMapping("/{productId}")
    public Result<Void> add(@PathVariable Long productId) {
        favoriteService.add(productId);
        return Result.ok();
    }

    @DeleteMapping("/{productId}")
    public Result<Void> delete(@PathVariable Long productId) {
        favoriteService.delete(productId);
        return Result.ok();
    }

    @GetMapping("/check/{productId}")
    public Result<Boolean> isFavorite(@PathVariable Long productId) {
        boolean favorite = favoriteService.isFavorite(productId);
        return Result.ok(favorite);
    }
}
