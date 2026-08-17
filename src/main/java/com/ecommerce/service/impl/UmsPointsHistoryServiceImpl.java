package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.UmsPointsHistory;
import com.ecommerce.mapper.UmsPointsHistoryMapper;
import com.ecommerce.service.UmsPointsHistoryService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class UmsPointsHistoryServiceImpl extends ServiceImpl<UmsPointsHistoryMapper, UmsPointsHistory> implements UmsPointsHistoryService {

    @Resource
    private UmsPointsHistoryMapper historyMapper;

    @Override
    public PageResult<UmsPointsHistory> listPage(Map<String, Object> params) {
        Integer pageNum = Integer.parseInt(params.get("pageNum").toString());
        Integer pageSize = Integer.parseInt(params.get("pageSize").toString());
        Long userId = null;
        String userIdStr = params.get("userId") != null ? params.get("userId").toString() : null;
        if (userIdStr != null && !userIdStr.isEmpty()) {
            userId = Long.parseLong(userIdStr);
        }
        String userName = (String) params.get("userName");
        Integer type = null;
        String typeStr = params.get("type") != null ? params.get("type").toString() : null;
        if (typeStr != null && !typeStr.isEmpty()) {
            type = Integer.parseInt(typeStr);
        }
        String startDate = (String) params.get("startDate");
        String endDate = (String) params.get("endDate");

        Page<UmsPointsHistory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UmsPointsHistory> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(UmsPointsHistory::getUserId, userId);
        }
        if (userName != null && !userName.isEmpty()) {
            wrapper.like(UmsPointsHistory::getUserName, userName);
        }
        if (type != null) {
            wrapper.eq(UmsPointsHistory::getType, type);
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(UmsPointsHistory::getCreateTime, LocalDateTime.parse(startDate + "T00:00:00"));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(UmsPointsHistory::getCreateTime, LocalDateTime.parse(endDate + "T23:59:59"));
        }
        wrapper.orderByDesc(UmsPointsHistory::getCreateTime);

        page = historyMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public void addHistory(Long userId, String userName, Integer points, Integer type, String reason, Integer balance) {
        UmsPointsHistory history = new UmsPointsHistory();
        history.setUserId(userId);
        history.setUserName(userName);
        history.setPoints(points);
        history.setType(type);
        history.setReason(reason);
        history.setBalance(balance);
        history.setCreateTime(LocalDateTime.now());
        historyMapper.insert(history);
    }
}