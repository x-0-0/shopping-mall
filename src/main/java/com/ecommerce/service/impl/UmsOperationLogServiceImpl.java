package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.common.PageQuery;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.UmsOperationLog;
import com.ecommerce.mapper.UmsOperationLogMapper;
import com.ecommerce.service.UmsOperationLogService;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.vo.OperationLogVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class UmsOperationLogServiceImpl implements UmsOperationLogService {

    @Autowired
    private UmsOperationLogMapper operationLogMapper;

    @Autowired
    private RedisUtil redisUtil;

    private static final String LOG_COUNT_KEY = "mall:operation:log:count:";

    private static final Map<Integer, String> BUSINESS_TYPE_MAP = new HashMap<>();
    static {
        BUSINESS_TYPE_MAP.put(1, "login");
        BUSINESS_TYPE_MAP.put(2, "query");
        BUSINESS_TYPE_MAP.put(3, "add");
        BUSINESS_TYPE_MAP.put(4, "update");
        BUSINESS_TYPE_MAP.put(5, "delete");
        BUSINESS_TYPE_MAP.put(6, "export");
        BUSINESS_TYPE_MAP.put(7, "import");
        BUSINESS_TYPE_MAP.put(8, "logout");
    }

    private static final Map<String, String> MODULE_MAP = new HashMap<>();
    static {
        MODULE_MAP.put("/product", "product");
        MODULE_MAP.put("/order", "order");
        MODULE_MAP.put("/user", "user");
        MODULE_MAP.put("/coupon", "marketing");
        MODULE_MAP.put("/promotion", "marketing");
        MODULE_MAP.put("/seckill", "marketing");
        MODULE_MAP.put("/payment", "finance");
        MODULE_MAP.put("/refund", "finance");
        MODULE_MAP.put("/finance", "finance");
        MODULE_MAP.put("/admin", "system");
        MODULE_MAP.put("/role", "system");
        MODULE_MAP.put("/menu", "system");
        MODULE_MAP.put("/content", "content");
        MODULE_MAP.put("/banner", "content");
        MODULE_MAP.put("/dict", "content");
    }

    private String inferModule(String requestUrl, String method) {
        if (requestUrl != null) {
            for (Map.Entry<String, String> entry : MODULE_MAP.entrySet()) {
                if (requestUrl.contains(entry.getKey())) {
                    return entry.getValue();
                }
            }
        }
        if (method != null) {
            if (method.contains("Product")) return "product";
            if (method.contains("Order")) return "order";
            if (method.contains("User")) return "user";
            if (method.contains("Coupon") || method.contains("Promotion") || method.contains("Seckill")) return "marketing";
            if (method.contains("Payment") || method.contains("Refund") || method.contains("Finance")) return "finance";
            if (method.contains("Admin") || method.contains("Role") || method.contains("Menu") || method.contains("OperationLog")) return "system";
            if (method.contains("Banner") || method.contains("Content") || method.contains("Dict")) return "content";
        }
        return "system";
    }

    @Override
    public PageResult<OperationLogVO> listPage(PageQuery pageQuery) {
        Page<UmsOperationLog> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        QueryWrapper<UmsOperationLog> wrapper = new QueryWrapper<>();

        if (pageQuery.getOperator() != null && !pageQuery.getOperator().isEmpty()) {
            wrapper.like("username", pageQuery.getOperator());
        }
        if (pageQuery.getOperationType() != null && !pageQuery.getOperationType().isEmpty()) {
            Integer businessType = null;
            for (Map.Entry<Integer, String> entry : BUSINESS_TYPE_MAP.entrySet()) {
                if (entry.getValue().equals(pageQuery.getOperationType())) {
                    businessType = entry.getKey();
                    break;
                }
            }
            if (businessType != null) {
                wrapper.eq("business_type", businessType);
            }
        }
        if (pageQuery.getModule() != null && !pageQuery.getModule().isEmpty()) {
            List<String> urlPatterns = new java.util.ArrayList<>();
            for (Map.Entry<String, String> entry : MODULE_MAP.entrySet()) {
                if (entry.getValue().equals(pageQuery.getModule())) {
                    urlPatterns.add(entry.getKey());
                }
            }
            if (!urlPatterns.isEmpty()) {
                wrapper.and(w -> {
                    for (int i = 0; i < urlPatterns.size(); i++) {
                        if (i == 0) {
                            w.like("request_url", urlPatterns.get(i));
                        } else {
                            w.or().like("request_url", urlPatterns.get(i));
                        }
                    }
                });
            }
        }
        if (pageQuery.getStartTime() != null) {
            wrapper.ge("create_time", pageQuery.getStartTime().atStartOfDay());
        }
        if (pageQuery.getEndTime() != null) {
            wrapper.le("create_time", pageQuery.getEndTime().atTime(LocalTime.MAX));
        }

        wrapper.orderByDesc("create_time");
        Page<UmsOperationLog> pageResult = operationLogMapper.selectPage(page, wrapper);

        List<OperationLogVO> voList = pageResult.getRecords().stream().map(log -> {
            OperationLogVO vo = new OperationLogVO();
            BeanUtil.copyProperties(log, vo);
            vo.setOperator(log.getUsername());
            vo.setOperationType(log.getBusinessType() != null ? BUSINESS_TYPE_MAP.getOrDefault(log.getBusinessType(), log.getBusinessType().toString()) : null);
            vo.setOperationDesc(log.getTitle());
            vo.setRequestParams(log.getRequestParams());
            vo.setModule(inferModule(log.getRequestUrl(), log.getMethod()));
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(voList, pageResult.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize());
    }

    @Override
    public void add(UmsOperationLog log) {
        operationLogMapper.insert(log);
        redisUtil.incr(LOG_COUNT_KEY + "total", 1);
        redisUtil.incr(LOG_COUNT_KEY + "today", 1);
        redisUtil.expire(LOG_COUNT_KEY + "today", 86400, TimeUnit.SECONDS);
    }

    @Override
    @Async("operationLogExecutor")
    public void asyncSave(UmsOperationLog log) {
        try {
            operationLogMapper.insert(log);
            redisUtil.incr(LOG_COUNT_KEY + "total", 1);
            redisUtil.incr(LOG_COUNT_KEY + "today", 1);
            redisUtil.expire(LOG_COUNT_KEY + "today", 86400, TimeUnit.SECONDS);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
