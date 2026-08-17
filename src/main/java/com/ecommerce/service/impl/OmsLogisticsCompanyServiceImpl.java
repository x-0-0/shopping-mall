package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.OmsLogisticsCompany;
import com.ecommerce.entity.OmsOrder;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.OmsLogisticsCompanyMapper;
import com.ecommerce.mapper.OmsOrderMapper;
import com.ecommerce.service.OmsLogisticsCompanyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

@Service
public class OmsLogisticsCompanyServiceImpl extends ServiceImpl<OmsLogisticsCompanyMapper, OmsLogisticsCompany> implements OmsLogisticsCompanyService {

    @Resource
    private OmsLogisticsCompanyMapper logisticsCompanyMapper;

    @Resource
    private OmsOrderMapper orderMapper;

    @Override
    public List<OmsLogisticsCompany> listAll() {
        LambdaQueryWrapper<OmsLogisticsCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsLogisticsCompany::getDeleted, 0)
                .eq(OmsLogisticsCompany::getStatus, 1)
                .orderByAsc(OmsLogisticsCompany::getSort);
        return logisticsCompanyMapper.selectList(wrapper);
    }

    @Override
    public PageResult<OmsLogisticsCompany> listPage(Map<String, Object> params) {
        Integer pageNum = Integer.parseInt(params.get("pageNum").toString());
        Integer pageSize = Integer.parseInt(params.get("pageSize").toString());
        String name = (String) params.get("name");
        Integer status = params.get("status") != null ? Integer.parseInt(params.get("status").toString()) : null;

        Page<OmsLogisticsCompany> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OmsLogisticsCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsLogisticsCompany::getDeleted, 0);
        if (name != null && !name.isEmpty()) {
            wrapper.like(OmsLogisticsCompany::getName, name);
        }
        if (status != null) {
            wrapper.eq(OmsLogisticsCompany::getStatus, status);
        }
        wrapper.orderByAsc(OmsLogisticsCompany::getSort);

        page = logisticsCompanyMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(OmsLogisticsCompany company) {
        LambdaQueryWrapper<OmsLogisticsCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsLogisticsCompany::getCode, company.getCode())
                .eq(OmsLogisticsCompany::getDeleted, 0);
        if (logisticsCompanyMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("物流公司编码已存在");
        }
        logisticsCompanyMapper.insert(company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCompany(OmsLogisticsCompany company) {
        OmsLogisticsCompany exist = logisticsCompanyMapper.selectById(company.getId());
        if (exist == null || exist.getDeleted() == 1) {
            throw new BusinessException("物流公司不存在");
        }
        logisticsCompanyMapper.updateById(company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        OmsLogisticsCompany company = logisticsCompanyMapper.selectById(id);
        if (company == null || company.getDeleted() == 1) {
            throw new BusinessException("物流公司不存在");
        }
        
        checkOrderAssociation(company.getCode());
        
        LambdaUpdateWrapper<OmsLogisticsCompany> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsLogisticsCompany::getId, id)
                .set(OmsLogisticsCompany::getDeleted, 1);
        logisticsCompanyMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要删除的物流公司");
        }
        
        List<OmsLogisticsCompany> companies = logisticsCompanyMapper.selectBatchIds(ids);
        for (OmsLogisticsCompany company : companies) {
            if (company != null && company.getDeleted() == 0) {
                checkOrderAssociation(company.getCode());
                LambdaUpdateWrapper<OmsLogisticsCompany> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(OmsLogisticsCompany::getId, company.getId())
                        .set(OmsLogisticsCompany::getDeleted, 1);
                logisticsCompanyMapper.update(null, updateWrapper);
            }
        }
    }

    private void checkOrderAssociation(String companyCode) {
        LambdaQueryWrapper<OmsOrder> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(OmsOrder::getDeliveryCompany, companyCode)
                .eq(OmsOrder::getDeleted, 0);
        long count = orderMapper.selectCount(orderWrapper);
        if (count > 0) {
            throw new BusinessException("该物流公司存在关联订单，无法删除");
        }
    }

    @Override
    public Map<String, Object> getTrack(String companyCode, String trackingNo) {
        Map<String, Object> result = new HashMap<>();
        result.put("trackingNo", trackingNo);
        
        String companyName = getCompanyName(companyCode);
        result.put("company", companyName);
        result.put("companyCode", companyCode);
        
        List<Map<String, Object>> tracks = generateTrackData();
        result.put("tracks", tracks);
        result.put("currentStatus", "运输中");
        
        return result;
    }

    private String getCompanyName(String companyCode) {
        Map<String, String> companyMap = new HashMap<>();
        companyMap.put("SF", "顺丰速运");
        companyMap.put("YT", "圆通速递");
        companyMap.put("ZT", "中通快递");
        companyMap.put("ST", "申通快递");
        companyMap.put("YD", "韵达快递");
        companyMap.put("JD", "京东物流");
        companyMap.put("EMS", "EMS");
        companyMap.put("TT", "天天快递");
        return companyMap.getOrDefault(companyCode, "未知物流");
    }

    private List<Map<String, Object>> generateTrackData() {
        List<Map<String, Object>> tracks = new ArrayList<>();
        
        Map<String, Object> track1 = new HashMap<>();
        track1.put("time", "2026-07-03 14:30:00");
        track1.put("description", "快件已到达【北京顺义集散中心】");
        track1.put("status", "transit");
        track1.put("location", "北京顺义");
        tracks.add(track1);
        
        Map<String, Object> track2 = new HashMap<>();
        track2.put("time", "2026-07-03 08:15:00");
        track2.put("description", "快件已从【上海虹桥集散中心】发出");
        track2.put("status", "transit");
        track2.put("location", "上海虹桥");
        tracks.add(track2);
        
        Map<String, Object> track3 = new HashMap<>();
        track3.put("time", "2026-07-02 22:00:00");
        track3.put("description", "快件已到达【上海虹桥集散中心】");
        track3.put("status", "transit");
        track3.put("location", "上海虹桥");
        tracks.add(track3);
        
        Map<String, Object> track4 = new HashMap<>();
        track4.put("time", "2026-07-02 18:30:00");
        track4.put("description", "快件已被揽收");
        track4.put("status", "picked");
        track4.put("location", "上海浦东新区");
        tracks.add(track4);
        
        return tracks;
    }
}