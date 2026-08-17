package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.dto.SkuStockDTO;
import com.ecommerce.dto.SpuAddDTO;
import com.ecommerce.dto.SpuQueryDTO;
import com.ecommerce.dto.SpuUpdateDTO;
import com.ecommerce.entity.PmsCategory;
import com.ecommerce.entity.PmsProductSku;
import com.ecommerce.entity.PmsProductSpec;
import com.ecommerce.entity.PmsProductSpu;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.PmsCategoryMapper;
import com.ecommerce.mapper.PmsProductSkuMapper;
import com.ecommerce.mapper.PmsProductSpecMapper;
import com.ecommerce.mapper.PmsProductSpuMapper;
import com.ecommerce.service.PmsCategoryService;
import com.ecommerce.service.PmsProductService;
import com.ecommerce.service.PmsProductSkuService;
import com.ecommerce.utils.BloomFilterHelper;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.ProductDetailVO;
import com.ecommerce.vo.ProductSpecVO;
import com.ecommerce.vo.SkuVO;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import com.ecommerce.vo.SpuDetailVO;
import com.ecommerce.vo.SpuListVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class PmsProductServiceImpl implements PmsProductService {

    private static final Logger log = LoggerFactory.getLogger(PmsProductServiceImpl.class);

    @Autowired
    private PmsProductSpuMapper spuMapper;

    @Autowired
    private PmsProductSkuMapper skuMapper;

    @Autowired
    private PmsProductSpecMapper specMapper;

    @Autowired
    private PmsCategoryMapper categoryMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private BloomFilterHelper bloomFilterHelper;

    @Autowired
    private PmsCategoryService categoryService;

    @Autowired
    private PmsProductSkuService skuService;

    @Value("${mall.redis.prefix.product-detail:mall:product:detail:}")
    private String productDetailKey;

    @Value("${mall.cache.product-expire:3600}")
    private long productExpire;

    @Value("${mall.redis.prefix.bloom-filter:mall:bloom:product}")
    private String bloomFilterKey;

    private static final String VIEW_COUNT_KEY = "mall:product:view:";
    private static final String SALE_COUNT_KEY = "mall:product:sale:";
    private static final String NULL_CACHE_VALUE = "NULL";

    @PostConstruct
    public void init() {
        try {
            initBloomFilter();
        } catch (Exception e) {
            log.warn("初始化布隆过滤器失败", e);
        }
    }

    @Override
    public PageResult<SpuListVO> listPage(SpuQueryDTO dto, Integer pageNum, Integer pageSize) {
        Page<SpuListVO> page = new Page<>(pageNum, pageSize);
        IPage<SpuListVO> result = spuMapper.selectSpuList(page, dto);
        return PageResult.of(result.getRecords(), result.getTotal(), pageNum, pageSize);
    }

    @Override
    public SpuDetailVO getDetail(Long id) {
        PmsProductSpu spu = spuMapper.selectById(id);
        if (spu == null) {
            throw new BusinessException("商品不存在");
        }

        SpuDetailVO vo = new SpuDetailVO();
        BeanUtil.copyProperties(spu, vo);

        PmsCategory category = categoryMapper.selectById(spu.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        List<SkuVO> skuList = skuService.listBySpuId(id);
        vo.setSkuList(skuList);

        List<ProductSpecVO> specList = getSpecListBySpuId(id);
        vo.setSpecList(specList);

        return vo;
    }

    private List<ProductSpecVO> getSpecListBySpuId(Long spuId) {
        LambdaQueryWrapper<PmsProductSpec> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProductSpec::getSpuId, spuId);
        wrapper.orderByAsc(PmsProductSpec::getSort);
        List<PmsProductSpec> specList = specMapper.selectList(wrapper);
        return specList.stream().map(spec -> {
            ProductSpecVO vo = new ProductSpecVO();
            BeanUtil.copyProperties(spec, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSpu(SpuAddDTO dto) {
        PmsProductSpu spu = new PmsProductSpu();
        BeanUtil.copyProperties(dto, spu);
        if (dto.getSubImages() != null) {
            spu.setImages(dto.getSubImages());
        }
        if (spu.getStatus() == null) {
            spu.setStatus(0);
        }
        if (spu.getSaleCount() == null) {
            spu.setSaleCount(0);
        }
        if (spu.getViewCount() == null) {
            spu.setViewCount(0);
        }
        spuMapper.insert(spu);

        Long spuId = spu.getId();

        if (dto.getSkuList() != null && !dto.getSkuList().isEmpty()) {
            for (SpuAddDTO.SkuAddDTO skuDTO : dto.getSkuList()) {
                PmsProductSku sku = new PmsProductSku();
                BeanUtil.copyProperties(skuDTO, sku);
                sku.setSpuId(spuId);
                if (sku.getStock() == null) {
                    sku.setStock(0);
                }
                if (sku.getStatus() == null) {
                    sku.setStatus(1);
                }
                skuMapper.insert(sku);
            }
        }

        if (dto.getSpecList() != null && !dto.getSpecList().isEmpty()) {
            for (SpuAddDTO.SpecAddDTO specDTO : dto.getSpecList()) {
                PmsProductSpec spec = new PmsProductSpec();
                BeanUtil.copyProperties(specDTO, spec);
                spec.setSpuId(spuId);
                if (spec.getSort() == null) {
                    spec.setSort(0);
                }
                specMapper.insert(spec);
            }
        }

        if (spu.getStatus() == 1) {
            bloomFilterHelper.add(spuId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSpu(SpuUpdateDTO dto) {
        PmsProductSpu existSpu = spuMapper.selectById(dto.getId());
        if (existSpu == null) {
            throw new BusinessException("商品不存在");
        }

        PmsProductSpu spu = new PmsProductSpu();
        BeanUtil.copyProperties(dto, spu);
        if (dto.getSubImages() != null) {
            spu.setImages(dto.getSubImages());
        }
        spuMapper.updateById(spu);

        Long spuId = dto.getId();

        if (dto.getSkuList() != null) {
            LambdaQueryWrapper<PmsProductSku> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PmsProductSku::getSpuId, spuId);
            skuMapper.delete(wrapper);

            for (SpuUpdateDTO.SkuUpdateDTO skuDTO : dto.getSkuList()) {
                PmsProductSku sku = new PmsProductSku();
                BeanUtil.copyProperties(skuDTO, sku);
                sku.setSpuId(spuId);
                sku.setId(null);
                if (sku.getStock() == null) {
                    sku.setStock(0);
                }
                if (sku.getStatus() == null) {
                    sku.setStatus(1);
                }
                skuMapper.insert(sku);
            }
        }

        if (dto.getSpecList() != null) {
            LambdaQueryWrapper<PmsProductSpec> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PmsProductSpec::getSpuId, spuId);
            specMapper.delete(wrapper);

            for (SpuUpdateDTO.SpecUpdateDTO specDTO : dto.getSpecList()) {
                PmsProductSpec spec = new PmsProductSpec();
                BeanUtil.copyProperties(specDTO, spec);
                spec.setSpuId(spuId);
                spec.setId(null);
                if (spec.getSort() == null) {
                    spec.setSort(0);
                }
                specMapper.insert(spec);
            }
        }

        deleteProductCache(spuId);

        if (dto.getStatus() != null) {
            if (dto.getStatus() == 1) {
                bloomFilterHelper.add(spuId);
            }
        } else if (existSpu.getStatus() == 1) {
            bloomFilterHelper.add(spuId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSpu(Long id) {
        PmsProductSpu spu = spuMapper.selectById(id);
        if (spu == null) {
            throw new BusinessException("商品不存在");
        }

        spuMapper.deleteById(id);

        LambdaQueryWrapper<PmsProductSku> skuWrapper = new LambdaQueryWrapper<>();
        skuWrapper.eq(PmsProductSku::getSpuId, id);
        skuMapper.delete(skuWrapper);

        LambdaQueryWrapper<PmsProductSpec> specWrapper = new LambdaQueryWrapper<>();
        specWrapper.eq(PmsProductSpec::getSpuId, id);
        specMapper.delete(specWrapper);

        deleteProductCache(id);
    }

    @Override
    public void onSale(Long id) {
        PmsProductSpu spu = spuMapper.selectById(id);
        if (spu == null) {
            throw new BusinessException("商品不存在");
        }
        PmsProductSpu update = new PmsProductSpu();
        update.setId(id);
        update.setStatus(1);
        spuMapper.updateById(update);
        bloomFilterHelper.add(id);
        deleteProductCache(id);
    }

    @Override
    public void offSale(Long id) {
        PmsProductSpu spu = spuMapper.selectById(id);
        if (spu == null) {
            throw new BusinessException("商品不存在");
        }
        PmsProductSpu update = new PmsProductSpu();
        update.setId(id);
        update.setStatus(0);
        spuMapper.updateById(update);
        deleteProductCache(id);
    }

    @Override
    public void adjustStock(SkuStockDTO dto) {
        PmsProductSku sku = skuMapper.selectById(dto.getSkuId());
        if (sku == null) {
            throw new BusinessException("SKU不存在");
        }
        if (dto.getQuantity() == null) {
            throw new BusinessException("库存数量不能为空");
        }
        skuService.updateStock(dto.getSkuId(), dto.getQuantity());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchOnSale(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            PmsProductSpu update = new PmsProductSpu();
            update.setId(id);
            update.setStatus(1);
            spuMapper.updateById(update);
            bloomFilterHelper.add(id);
            deleteProductCache(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchOffSale(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            PmsProductSpu update = new PmsProductSpu();
            update.setId(id);
            update.setStatus(0);
            spuMapper.updateById(update);
            deleteProductCache(id);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ProductDetailVO getProductDetail(Long spuId) {
        if (!bloomFilterHelper.mightContain(spuId)) {
            return null;
        }

        String cacheKey = productDetailKey + spuId;
        Object cacheObj = redisUtil.get(cacheKey);
        if (cacheObj != null) {
            if (NULL_CACHE_VALUE.equals(cacheObj)) {
                return null;
            }
            String jsonStr = JSON.toJSONString(cacheObj);
            return JSON.parseObject(jsonStr, ProductDetailVO.class);
        }

        ProductDetailVO detail = getProductDetailFromDb(spuId);
        long randomExpire = productExpire + ThreadLocalRandom.current().nextInt(600);

        if (detail == null) {
            redisUtil.set(cacheKey, NULL_CACHE_VALUE, 60, TimeUnit.SECONDS);
            return null;
        }

        redisUtil.set(cacheKey, detail, randomExpire, TimeUnit.SECONDS);
        return detail;
    }

    private ProductDetailVO getProductDetailFromDb(Long spuId) {
        PmsProductSpu spu = spuMapper.selectById(spuId);
        if (spu == null || spu.getStatus() != 1) {
            return null;
        }

        ProductDetailVO vo = new ProductDetailVO();
        BeanUtil.copyProperties(spu, vo);

        PmsCategory category = categoryMapper.selectById(spu.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
            List<String> categoryPath = categoryService.getCategoryPath(spu.getCategoryId());
            vo.setCategoryPath(categoryPath);
        }

        if (spu.getSubImages() != null && !spu.getSubImages().isEmpty()) {
            try {
                List<String> subImageList = Arrays.asList(spu.getSubImages().split(","));
                vo.setSubImageList(subImageList);
            } catch (Exception e) {
                vo.setSubImageList(new ArrayList<>());
            }
        }

        List<SkuVO> skuList = skuService.listBySpuId(spuId);
        vo.setSkuList(skuList);

        if (skuList != null && !skuList.isEmpty()) {
            BigDecimal minPrice = skuList.stream()
                    .map(SkuVO::getPrice)
                    .filter(p -> p != null)
                    .min(BigDecimal::compareTo)
                    .orElse(null);
            BigDecimal maxPrice = skuList.stream()
                    .map(SkuVO::getPrice)
                    .filter(p -> p != null)
                    .max(BigDecimal::compareTo)
                    .orElse(null);
            Integer totalStock = skuList.stream()
                    .map(SkuVO::getStock)
                    .filter(s -> s != null)
                    .mapToInt(Integer::intValue)
                    .sum();
            vo.setMinPrice(minPrice);
            vo.setMaxPrice(maxPrice);
            vo.setTotalStock(totalStock);
            vo.setPrice(minPrice);
        }

        List<ProductSpecVO> specList = getSpecListBySpuId(spuId);
        vo.setSpecList(specList);

        String viewKey = VIEW_COUNT_KEY + spuId;
        Object viewCount = redisUtil.get(viewKey);
        if (viewCount != null) {
            vo.setViewCount(spu.getViewCount() + Integer.parseInt(viewCount.toString()));
        }

        String saleKey = SALE_COUNT_KEY + spuId;
        Object saleCount = redisUtil.get(saleKey);
        if (saleCount != null) {
            vo.setSaleCount(spu.getSaleCount() + Integer.parseInt(saleCount.toString()));
        }

        return vo;
    }

    @Override
    public PageResult<SpuListVO> listProducts(ProductQueryDTO dto, Integer pageNum, Integer pageSize) {
        Page<SpuListVO> page = new Page<>(pageNum, pageSize);
        IPage<SpuListVO> result = spuMapper.selectOnSaleSpuList(page, dto);
        return PageResult.of(result.getRecords(), result.getTotal(), pageNum, pageSize);
    }

    @Override
    public SkuVO getSkuInfo(Long skuId) {
        return skuService.getById(skuId);
    }

    @Override
    public void incrementViewCount(Long spuId) {
        String viewKey = VIEW_COUNT_KEY + spuId;
        redisUtil.incr(viewKey, 1);
        redisUtil.expire(viewKey, 86400, TimeUnit.SECONDS);
    }

    @Override
    public void incrementSaleCount(Long spuId, Integer count) {
        if (count == null || count <= 0) {
            return;
        }
        String saleKey = SALE_COUNT_KEY + spuId;
        redisUtil.incr(saleKey, count);
        redisUtil.expire(saleKey, 86400, TimeUnit.SECONDS);
    }

    @Override
    public void initBloomFilter() {
        List<Long> allSpuIds = spuMapper.selectAllSpuIds();
        if (allSpuIds != null && !allSpuIds.isEmpty()) {
            bloomFilterHelper.addAll(allSpuIds);
            log.info("布隆过滤器初始化完成，共加载{}个商品", allSpuIds.size());
        }
    }

    private void deleteProductCache(Long spuId) {
        String cacheKey = productDetailKey + spuId;
        redisUtil.del(cacheKey);
    }

    @Override
    public byte[] exportProducts(SpuQueryDTO dto) {
        LambdaQueryWrapper<PmsProductSpu> wrapper = new LambdaQueryWrapper<>();
        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.like(PmsProductSpu::getName, dto.getKeyword());
        }
        if (dto.getCategoryId() != null) {
            wrapper.eq(PmsProductSpu::getCategoryId, dto.getCategoryId());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(PmsProductSpu::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(PmsProductSpu::getCreateTime);
        
        List<PmsProductSpu> spuList = spuMapper.selectList(wrapper);
        
        List<SpuListVO> voList = spuList.stream().map(spu -> {
            SpuListVO vo = new SpuListVO();
            BeanUtil.copyProperties(spu, vo);
            
            List<PmsProductSku> skus = skuMapper.selectBySpuId(spu.getId());
            if (!skus.isEmpty()) {
                vo.setMinPrice(skus.stream().map(PmsProductSku::getPrice).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
                vo.setMaxPrice(skus.stream().map(PmsProductSku::getPrice).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
                vo.setTotalStock(skus.stream().mapToInt(PmsProductSku::getStock).sum());
            }
            
            if (spu.getCategoryId() != null) {
                PmsCategory category = categoryMapper.selectById(spu.getCategoryId());
                if (category != null) {
                    vo.setCategoryName(category.getName());
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
        
        cn.hutool.poi.excel.ExcelWriter writer = cn.hutool.poi.excel.ExcelUtil.getWriter(true);
        
        writer.writeRow(Arrays.asList("ID", "商品名称", "分类名称", "最低价格", "最高价格", "库存", "销量", "浏览量", "状态", "创建时间"));
        
        voList.forEach(vo -> {
            writer.writeRow(Arrays.asList(
                vo.getId(),
                vo.getName(),
                vo.getCategoryName() != null ? vo.getCategoryName() : "",
                vo.getMinPrice() != null ? vo.getMinPrice().doubleValue() : 0,
                vo.getMaxPrice() != null ? vo.getMaxPrice().doubleValue() : 0,
                vo.getTotalStock() != null ? vo.getTotalStock() : 0,
                vo.getSaleCount() != null ? vo.getSaleCount() : 0,
                vo.getViewCount() != null ? vo.getViewCount() : 0,
                vo.getStatus() != null && vo.getStatus() == 1 ? "上架" : "下架",
                vo.getCreateTime() != null ? vo.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : ""
            ));
        });
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        writer.flush(outputStream);
        writer.close();
        return outputStream.toByteArray();
    }
}
