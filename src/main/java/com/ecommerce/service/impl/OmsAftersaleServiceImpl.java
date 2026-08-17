package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.OmsAftersale;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.OmsAftersaleMapper;
import com.ecommerce.service.OmsAftersaleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class OmsAftersaleServiceImpl extends ServiceImpl<OmsAftersaleMapper, OmsAftersale> implements OmsAftersaleService {

    @Resource
    private OmsAftersaleMapper aftersaleMapper;

    @Override
    public PageResult<OmsAftersale> listPage(Map<String, Object> params) {
        Integer pageNum = Integer.parseInt(params.get("pageNum").toString());
        Integer pageSize = Integer.parseInt(params.get("pageSize").toString());
        String aftersaleNo = (String) params.get("aftersaleNo");
        String orderNo = (String) params.get("orderNo");
        Integer type = params.get("type") != null ? Integer.parseInt(params.get("type").toString()) : null;
        Integer status = params.get("status") != null ? Integer.parseInt(params.get("status").toString()) : null;

        Page<OmsAftersale> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OmsAftersale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsAftersale::getDeleted, 0);

        if (aftersaleNo != null && !aftersaleNo.isEmpty()) {
            wrapper.like(OmsAftersale::getAftersaleNo, aftersaleNo);
        }
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like(OmsAftersale::getOrderNo, orderNo);
        }
        if (type != null) {
            wrapper.eq(OmsAftersale::getType, type);
        }
        if (status != null) {
            wrapper.eq(OmsAftersale::getStatus, status);
        }

        wrapper.orderByDesc(OmsAftersale::getCreateTime);
        IPage<OmsAftersale> result = aftersaleMapper.selectPage(page, wrapper);

        return PageResult.of(result.getRecords(), result.getTotal(), pageNum, pageSize);
    }

    @Override
    public OmsAftersale getDetail(Long id) {
        OmsAftersale aftersale = aftersaleMapper.selectById(id);
        if (aftersale == null || aftersale.getDeleted() == 1) {
            throw new BusinessException("售后不存在");
        }
        return aftersale;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, Integer status, String remark) {
        OmsAftersale aftersale = getDetail(id);
        if (aftersale.getStatus() != 0) {
            throw new BusinessException("当前售后状态不支持审核");
        }

        LambdaUpdateWrapper<OmsAftersale> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsAftersale::getId, id)
                .set(OmsAftersale::getStatus, status)
                .set(OmsAftersale::getAuditTime, LocalDateTime.now())
                .set(OmsAftersale::getAuditRemark, remark);
        aftersaleMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmRefund(Long id) {
        OmsAftersale aftersale = getDetail(id);
        if (aftersale.getStatus() != 4) {
            throw new BusinessException("当前售后状态不支持退款");
        }

        LambdaUpdateWrapper<OmsAftersale> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsAftersale::getId, id)
                .set(OmsAftersale::getStatus, 5)
                .set(OmsAftersale::getRefundTime, LocalDateTime.now());
        aftersaleMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAftersale(Long id, Map<String, Object> data) {
        OmsAftersale aftersale = getDetail(id);
        Integer action = (Integer) data.get("action");
        String remark = (String) data.get("remark");

        if (action == 1) {
            if (aftersale.getStatus() != 3) {
                throw new BusinessException("当前售后状态不支持确认退货");
            }
            LambdaUpdateWrapper<OmsAftersale> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(OmsAftersale::getId, id)
                    .set(OmsAftersale::getStatus, 4)
                    .set(OmsAftersale::getAuditRemark, remark);
            aftersaleMapper.update(null, updateWrapper);
        } else if (action == 2) {
            LambdaUpdateWrapper<OmsAftersale> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(OmsAftersale::getId, id)
                    .set(OmsAftersale::getStatus, 6)
                    .set(OmsAftersale::getAuditRemark, remark);
            aftersaleMapper.update(null, updateWrapper);
        } else {
            throw new BusinessException("无效的处理方式");
        }
    }
}