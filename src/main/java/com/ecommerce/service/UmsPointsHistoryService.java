package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.UmsPointsHistory;

import java.util.Map;

public interface UmsPointsHistoryService extends IService<UmsPointsHistory> {

    PageResult<UmsPointsHistory> listPage(Map<String, Object> params);

    void addHistory(Long userId, String userName, Integer points, Integer type, String reason, Integer balance);
}