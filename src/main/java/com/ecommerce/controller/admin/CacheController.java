package com.ecommerce.controller.admin;

import com.ecommerce.cache.CachePreheatService;
import com.ecommerce.cache.CacheService;
import com.ecommerce.common.Result;
import com.ecommerce.config.CacheDegradeConfig;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Api(tags = "缓存管理")
@RestController
@RequestMapping("/admin/cache")
public class CacheController {

    @Resource
    private CacheService cacheService;

    @Resource
    private CachePreheatService cachePreheatService;

    @Resource
    private CacheDegradeConfig cacheDegradeConfig;

    @ApiOperation("缓存key列表")
    @GetMapping("/keys")
    public Result<Set<String>> getKeys(@RequestParam(required = false, defaultValue = "*") String pattern) {
        return Result.ok(cacheService.keys(pattern));
    }

    @ApiOperation("删除指定缓存")
    @DeleteMapping("/{key}")
    public Result<Void> deleteCache(@PathVariable String key) {
        cacheService.delete(key);
        return Result.ok();
    }

    @ApiOperation("清空缓存")
    @DeleteMapping("/clear")
    public Result<Void> clearCache(@RequestParam(required = false) String pattern) {
        if (pattern != null && !pattern.isEmpty()) {
            Set<String> keys = cacheService.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                cacheService.delete(keys);
            }
        } else {
            Set<String> keys = cacheService.keys("mall:*");
            if (keys != null && !keys.isEmpty()) {
                cacheService.delete(keys);
            }
        }
        return Result.ok();
    }

    @ApiOperation("手动预热缓存")
    @PostMapping("/preheat")
    public Result<Void> preheatCache(@RequestParam(required = false) String type) {
        if (type == null || type.isEmpty() || "all".equals(type)) {
            new Thread(() -> cachePreheatService.preheatAll()).start();
        } else {
            switch (type) {
                case "product":
                    new Thread(() -> cachePreheatService.preheatProducts()).start();
                    break;
                case "category":
                    new Thread(() -> cachePreheatService.preheatCategories()).start();
                    break;
                case "seckill":
                    new Thread(() -> cachePreheatService.preheatSeckill(null)).start();
                    break;
                case "coupon":
                    new Thread(() -> cachePreheatService.preheatCoupons()).start();
                    break;
                case "admin-menu":
                    new Thread(() -> cachePreheatService.preheatAdminMenus()).start();
                    break;
                case "bloom-filter":
                    new Thread(() -> cachePreheatService.initBloomFilter()).start();
                    break;
                default:
                    new Thread(() -> cachePreheatService.preheatAll()).start();
                    break;
            }
        }
        return Result.ok();
    }

    @ApiOperation("缓存统计信息")
    @GetMapping("/stats")
    public Result<CacheStatsVO> getStats() {
        CacheStatsVO stats = new CacheStatsVO();
        try {
            Set<String> allKeys = cacheService.keys("mall:*");
            stats.setTotalKeys(allKeys != null ? allKeys.size() : 0);

            Set<String> productKeys = cacheService.keys("mall:product:*");
            stats.setProductKeys(productKeys != null ? productKeys.size() : 0);

            Set<String> userKeys = cacheService.keys("mall:user:*");
            stats.setUserKeys(userKeys != null ? userKeys.size() : 0);

            Set<String> orderKeys = cacheService.keys("mall:order:*");
            stats.setOrderKeys(orderKeys != null ? orderKeys.size() : 0);

            Set<String> seckillKeys = cacheService.keys("mall:seckill:*");
            stats.setSeckillKeys(seckillKeys != null ? seckillKeys.size() : 0);

            Set<String> couponKeys = cacheService.keys("mall:coupon:*");
            stats.setCouponKeys(couponKeys != null ? couponKeys.size() : 0);

            stats.setDegradeEnabled(cacheDegradeConfig.isDegradeEnabled());
        } catch (Exception e) {
            log.warn("获取缓存统计信息失败", e);
        }
        return Result.ok(stats);
    }

    @ApiOperation("开启缓存降级")
    @PostMapping("/degrade/enable")
    public Result<Void> enableDegrade() {
        cacheDegradeConfig.enableDegrade();
        return Result.ok();
    }

    @ApiOperation("关闭缓存降级")
    @PostMapping("/degrade/disable")
    public Result<Void> disableDegrade() {
        cacheDegradeConfig.disableDegrade();
        return Result.ok();
    }

    @ApiOperation("获取缓存降级状态")
    @GetMapping("/degrade/status")
    public Result<Map<String, Object>> getDegradeStatus() {
        Map<String, Object> result = new HashMap<>();
        result.put("degradeEnabled", cacheDegradeConfig.isDegradeEnabled());
        result.put("localDegradeFlag", cacheDegradeConfig.getLocalDegradeFlag());
        return Result.ok(result);
    }

    @Data
    public static class CacheStatsVO {
        private int totalKeys;
        private int productKeys;
        private int userKeys;
        private int orderKeys;
        private int seckillKeys;
        private int couponKeys;
        private boolean degradeEnabled;
    }
}
