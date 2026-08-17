package com.ecommerce.cache;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.entity.*;
import com.ecommerce.mapper.*;
import com.ecommerce.service.PmsCategoryService;
import com.ecommerce.service.PmsProductService;
import com.ecommerce.service.SmsCouponService;
import com.ecommerce.service.UmsMenuService;
import com.ecommerce.utils.BloomFilterHelper;
import com.ecommerce.utils.PasswordUtil;
import com.ecommerce.vo.CategoryTreeVO;
import com.ecommerce.vo.CouponVO;
import com.ecommerce.vo.MenuVO;
import com.ecommerce.vo.SpuListVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CachePreheatService {

    @Resource
    private CacheService cacheService;

    @Resource
    private PmsProductService productService;

    @Resource
    private PmsCategoryService categoryService;

    @Resource
    private SmsCouponService couponService;

    @Resource
    private UmsMenuService menuService;

    @Resource
    private BloomFilterHelper bloomFilterHelper;

    @Resource
    private PmsProductSpuMapper productSpuMapper;

    @Resource
    private SmsSeckillActivityMapper seckillActivityMapper;

    @Resource
    private SmsSeckillSkuMapper seckillSkuMapper;

    @Resource
    private UmsAdminMapper adminMapper;

    @Value("${mall.redis.prefix.product-detail:mall:product:detail:}")
    private String productDetailPrefix;

    @Value("${mall.redis.prefix.category-tree:mall:category:tree}")
    private String categoryTreeKey;

    @Value("${mall.cache.product-expire:3600}")
    private long productExpire;

    @Value("${mall.cache.category-expire:86400}")
    private long categoryExpire;

    public void preheatProducts() {
        try {
            log.info("开始预热热门商品缓存");
            List<PmsProductSpu> hotProducts = productSpuMapper.selectList(
                    new LambdaQueryWrapper<PmsProductSpu>()
                            .eq(PmsProductSpu::getStatus, 1)
                            .orderByDesc(PmsProductSpu::getSaleCount)
                            .last("LIMIT 100")
            );

            for (PmsProductSpu spu : hotProducts) {
                try {
                    String key = productDetailPrefix + spu.getId();
                    if (!cacheService.hasKey(key)) {
                        Object detail = productService.getProductDetail(spu.getId());
                        if (detail != null) {
                            cacheService.setWithRandomExpire(key, detail, productExpire, 300, TimeUnit.SECONDS);
                        }
                    }
                } catch (Exception e) {
                    log.warn("预热商品缓存失败, spuId: {}", spu.getId(), e);
                }
            }
            log.info("热门商品缓存预热完成，共预热 {} 个商品", hotProducts.size());
        } catch (Exception e) {
            log.error("预热商品缓存异常", e);
        }
    }

    public void preheatCategories() {
        try {
            log.info("开始预热分类树缓存");
            List<CategoryTreeVO> categoryTree = categoryService.listTree();
            cacheService.setWithRandomExpire(categoryTreeKey, categoryTree, categoryExpire, 3600, TimeUnit.SECONDS);
            log.info("分类树缓存预热完成");
        } catch (Exception e) {
            log.error("预热分类树缓存异常", e);
        }
    }

    public void preheatSeckill(Long activityId) {
        try {
            log.info("开始预热秒杀商品缓存, activityId: {}", activityId);
            if (activityId == null) {
                List<SmsSeckillActivity> activities = seckillActivityMapper.selectList(
                        new LambdaQueryWrapper<SmsSeckillActivity>()
                                .eq(SmsSeckillActivity::getStatus, 1)
                );
                for (SmsSeckillActivity activity : activities) {
                    preheatSeckillActivity(activity);
                }
            } else {
                SmsSeckillActivity activity = seckillActivityMapper.selectById(activityId);
                if (activity != null) {
                    preheatSeckillActivity(activity);
                }
            }
            log.info("秒杀商品缓存预热完成");
        } catch (Exception e) {
            log.error("预热秒杀商品缓存异常", e);
        }
    }

    private void preheatSeckillActivity(SmsSeckillActivity activity) {
        try {
            List<SmsSeckillSku> seckillSkus = seckillSkuMapper.selectList(
                    new LambdaQueryWrapper<SmsSeckillSku>()
                            .eq(SmsSeckillSku::getActivityId, activity.getId())
            );
            for (SmsSeckillSku sku : seckillSkus) {
                String stockKey = "mall:seckill:stock:" + sku.getId();
                String productKey = "mall:seckill:product:" + sku.getId();
                cacheService.set(stockKey, sku.getStock(), 86400, TimeUnit.SECONDS);
                cacheService.set(productKey, sku, 86400, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            log.warn("预热秒杀活动失败, activityId: {}", activity.getId(), e);
        }
    }

    public void preheatCoupons() {
        try {
            log.info("开始预热优惠券缓存");
            List<CouponVO> availableCoupons = couponService.listAvailable(1, 100).getList();
            for (CouponVO coupon : availableCoupons) {
                try {
                    String key = "mall:coupon:detail:" + coupon.getId();
                    cacheService.setWithRandomExpire(key, coupon, 3600, 300, TimeUnit.SECONDS);
                } catch (Exception e) {
                    log.warn("预热优惠券缓存失败, couponId: {}", coupon.getId(), e);
                }
            }
            log.info("优惠券缓存预热完成，共预热 {} 个优惠券", availableCoupons.size());
        } catch (Exception e) {
            log.error("预热优惠券缓存异常", e);
        }
    }

    public void preheatAdminMenus() {
        try {
            log.info("开始预热管理员菜单权限缓存");
            List<UmsAdmin> admins = adminMapper.selectList(null);
            for (UmsAdmin admin : admins) {
                try {
                    List<MenuVO> menus = menuService.getMenusByAdminId(admin.getId());
                    List<String> perms = menuService.getPermsByAdminId(admin.getId());
                    cacheService.set("mall:admin:menus:" + admin.getId(), menus, 3600, TimeUnit.SECONDS);
                    cacheService.set("mall:admin:perms:" + admin.getId(), perms, 3600, TimeUnit.SECONDS);
                } catch (Exception e) {
                    log.warn("预热管理员菜单失败, adminId: {}", admin.getId(), e);
                }
            }
            log.info("管理员菜单权限缓存预热完成，共预热 {} 个管理员", admins.size());
        } catch (Exception e) {
            log.error("预热管理员菜单权限缓存异常", e);
        }
    }

    public void initBloomFilter() {
        try {
            log.info("开始初始化布隆过滤器");
            List<Long> productIds = productSpuMapper.selectList(
                    new LambdaQueryWrapper<PmsProductSpu>()
                            .eq(PmsProductSpu::getStatus, 1)
                            .select(PmsProductSpu::getId)
            ).stream().map(PmsProductSpu::getId).collect(Collectors.toList());

            bloomFilterHelper.addAll(productIds);
            log.info("布隆过滤器初始化完成，共添加 {} 个商品", productIds.size());
        } catch (Exception e) {
            log.error("初始化布隆过滤器异常", e);
        }
    }

    public void initAdminPassword() {
        try {
            log.info("开始初始化管理员密码");
            List<UmsAdmin> admins = adminMapper.selectList(null);
            String encodedPassword = PasswordUtil.encryptPassword("admin123", null);
            int count = 0;
            for (UmsAdmin admin : admins) {
                if (admin.getPassword() == null || admin.getPassword().isEmpty()) {
                    admin.setPassword(encodedPassword);
                    adminMapper.updateById(admin);
                    count++;
                }
            }
            log.info("管理员密码初始化完成，共初始化 {} 个管理员", count);
        } catch (Exception e) {
            log.error("初始化管理员密码异常", e);
        }
    }

    public void preheatAll() {
        log.info("========== 开始全量缓存预热 ==========");
        long startTime = System.currentTimeMillis();

        initAdminPassword();
        preheatProducts();
        preheatCategories();
        preheatSeckill(null);
        preheatCoupons();
        preheatAdminMenus();
        initBloomFilter();

        long costTime = System.currentTimeMillis() - startTime;
        log.info("========== 全量缓存预热完成，耗时: {}ms ==========", costTime);
    }
}
