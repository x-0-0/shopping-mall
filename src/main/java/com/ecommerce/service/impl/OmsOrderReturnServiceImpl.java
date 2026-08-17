package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.context.UserContext;
import com.ecommerce.dto.OrderQueryDTO;
import com.ecommerce.dto.OrderReturnApplyDTO;
import com.ecommerce.dto.OrderReturnHandleDTO;
import com.ecommerce.entity.OmsOrder;
import com.ecommerce.entity.OmsOrderItem;
import com.ecommerce.entity.OmsOrderReturn;
import com.ecommerce.enums.OrderStatusEnum;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.OmsOrderItemMapper;
import com.ecommerce.mapper.OmsOrderMapper;
import com.ecommerce.mapper.OmsOrderReturnMapper;
import com.ecommerce.service.OmsOrderReturnService;
import com.ecommerce.vo.OrderReturnVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OmsOrderReturnServiceImpl extends ServiceImpl<OmsOrderReturnMapper, OmsOrderReturn> implements OmsOrderReturnService {

    @Resource
    private OmsOrderMapper orderMapper;

    @Resource
    private OmsOrderItemMapper orderItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyReturn(OrderReturnApplyDTO dto) {
        Long userId = UserContext.getUserId();

        OmsOrder order = orderMapper.selectById(dto.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (!OrderStatusEnum.WAIT_RECEIVE.getCode().equals(order.getStatus())
                && !OrderStatusEnum.COMPLETED.getCode().equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不支持申请售后");
        }

        OmsOrderItem orderItem = orderItemMapper.selectById(dto.getOrderItemId());
        if (orderItem == null || !orderItem.getOrderId().equals(dto.getOrderId())) {
            throw new BusinessException("订单项不存在");
        }

        LambdaQueryWrapper<OmsOrderReturn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrderReturn::getOrderItemId, dto.getOrderItemId())
                .eq(OmsOrderReturn::getUserId, userId)
                .in(OmsOrderReturn::getStatus, 0, 1, 2);
        Long count = count(wrapper);
        if (count > 0) {
            throw new BusinessException("该商品已申请售后，请勿重复申请");
        }

        OmsOrderReturn orderReturn = new OmsOrderReturn();
        orderReturn.setOrderId(order.getId());
        orderReturn.setOrderNo(order.getOrderNo());
        orderReturn.setOrderItemId(orderItem.getId());
        orderReturn.setSkuId(orderItem.getSkuId());
        orderReturn.setSkuName(orderItem.getSkuName());
        orderReturn.setSkuPic(orderItem.getSkuPic());
        orderReturn.setSkuAttrs(orderItem.getSkuAttrs());
        orderReturn.setSkuQuantity(orderItem.getSkuQuantity());
        orderReturn.setReturnAmount(dto.getReturnAmount());
        orderReturn.setType(dto.getType());
        orderReturn.setReason(dto.getReason());
        orderReturn.setDescription(dto.getDescription());
        if (dto.getProofPics() != null && !dto.getProofPics().isEmpty()) {
            orderReturn.setProofPics(String.join(",", dto.getProofPics()));
        }
        orderReturn.setStatus(0);
        orderReturn.setUserId(userId);
        save(orderReturn);

        LambdaUpdateWrapper<OmsOrder> orderUpdate = new LambdaUpdateWrapper<>();
        orderUpdate.eq(OmsOrder::getId, order.getId())
                .set(OmsOrder::getStatus, OrderStatusEnum.AFTER_SALE.getCode());
        orderMapper.update(null, orderUpdate);
    }

    @Override
    public PageResult<OrderReturnVO> listUserReturns(Integer pageNum, Integer pageSize) {
        Long userId = UserContext.getUserId();
        Page<OmsOrderReturn> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OmsOrderReturn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrderReturn::getUserId, userId)
                .orderByDesc(OmsOrderReturn::getCreateTime);
        IPage<OmsOrderReturn> result = page(page, wrapper);

        List<OrderReturnVO> voList = result.getRecords().stream().map(item -> {
            OrderReturnVO vo = new OrderReturnVO();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), pageNum, pageSize);
    }

    @Override
    public OrderReturnVO getReturnDetail(Long id) {
        Long userId = UserContext.getUserId();
        OmsOrderReturn orderReturn = getById(id);
        if (orderReturn == null || !orderReturn.getUserId().equals(userId)) {
            throw new BusinessException("售后记录不存在");
        }
        OrderReturnVO vo = new OrderReturnVO();
        BeanUtils.copyProperties(orderReturn, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReturn(Long id) {
        Long userId = UserContext.getUserId();
        OmsOrderReturn orderReturn = getById(id);
        if (orderReturn == null || !orderReturn.getUserId().equals(userId)) {
            throw new BusinessException("售后记录不存在");
        }
        if (orderReturn.getStatus() != 0) {
            throw new BusinessException("当前售后状态不支持取消");
        }

        LambdaUpdateWrapper<OmsOrderReturn> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsOrderReturn::getId, id)
                .set(OmsOrderReturn::getStatus, 4);
        update(updateWrapper);

        OmsOrder order = orderMapper.selectById(orderReturn.getOrderId());
        if (order != null && OrderStatusEnum.AFTER_SALE.getCode().equals(order.getStatus())) {
            LambdaUpdateWrapper<OmsOrder> orderUpdate = new LambdaUpdateWrapper<>();
            orderUpdate.eq(OmsOrder::getId, order.getId())
                    .set(OmsOrder::getStatus, OrderStatusEnum.COMPLETED.getCode());
            orderMapper.update(null, orderUpdate);
        }
    }

    @Override
    public PageResult<OrderReturnVO> listPage(OrderQueryDTO dto) {
        Page<OmsOrderReturn> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<OmsOrderReturn> wrapper = new LambdaQueryWrapper<>();
        if (dto.getStatus() != null) {
            wrapper.eq(OmsOrderReturn::getStatus, dto.getStatus());
        }
        if (dto.getOrderNo() != null && !dto.getOrderNo().isEmpty()) {
            wrapper.like(OmsOrderReturn::getOrderNo, dto.getOrderNo());
        }
        wrapper.orderByDesc(OmsOrderReturn::getCreateTime);
        IPage<OmsOrderReturn> result = page(page, wrapper);

        List<OrderReturnVO> voList = result.getRecords().stream().map(item -> {
            OrderReturnVO vo = new OrderReturnVO();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    @Override
    public OrderReturnVO getDetail(Long id) {
        OmsOrderReturn orderReturn = getById(id);
        if (orderReturn == null) {
            throw new BusinessException("售后记录不存在");
        }
        OrderReturnVO vo = new OrderReturnVO();
        BeanUtils.copyProperties(orderReturn, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void agreeReturn(OrderReturnHandleDTO dto) {
        OmsOrderReturn orderReturn = getById(dto.getId());
        if (orderReturn == null) {
            throw new BusinessException("售后记录不存在");
        }
        if (orderReturn.getStatus() != 0) {
            throw new BusinessException("当前售后状态不支持此操作");
        }

        Long adminId = UserContext.getAdminId();
        LambdaUpdateWrapper<OmsOrderReturn> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsOrderReturn::getId, dto.getId())
                .set(OmsOrderReturn::getStatus, 1)
                .set(OmsOrderReturn::getHandleMan, adminId != null ? String.valueOf(adminId) : "admin")
                .set(OmsOrderReturn::getHandleTime, LocalDateTime.now())
                .set(OmsOrderReturn::getHandleRemark, dto.getHandleRemark());
        update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectReturn(OrderReturnHandleDTO dto) {
        OmsOrderReturn orderReturn = getById(dto.getId());
        if (orderReturn == null) {
            throw new BusinessException("售后记录不存在");
        }
        if (orderReturn.getStatus() != 0) {
            throw new BusinessException("当前售后状态不支持此操作");
        }

        Long adminId = UserContext.getAdminId();
        LambdaUpdateWrapper<OmsOrderReturn> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsOrderReturn::getId, dto.getId())
                .set(OmsOrderReturn::getStatus, 3)
                .set(OmsOrderReturn::getHandleMan, adminId != null ? String.valueOf(adminId) : "admin")
                .set(OmsOrderReturn::getHandleTime, LocalDateTime.now())
                .set(OmsOrderReturn::getHandleRemark, dto.getHandleRemark());
        update(updateWrapper);

        OmsOrder order = orderMapper.selectById(orderReturn.getOrderId());
        if (order != null && OrderStatusEnum.AFTER_SALE.getCode().equals(order.getStatus())) {
            LambdaUpdateWrapper<OmsOrder> orderUpdate = new LambdaUpdateWrapper<>();
            orderUpdate.eq(OmsOrder::getId, order.getId())
                    .set(OmsOrder::getStatus, OrderStatusEnum.COMPLETED.getCode());
            orderMapper.update(null, orderUpdate);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeRefund(Long id) {
        OmsOrderReturn orderReturn = getById(id);
        if (orderReturn == null) {
            throw new BusinessException("售后记录不存在");
        }
        if (orderReturn.getStatus() != 1) {
            throw new BusinessException("当前售后状态不支持此操作");
        }

        Long adminId = UserContext.getAdminId();
        LambdaUpdateWrapper<OmsOrderReturn> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsOrderReturn::getId, id)
                .set(OmsOrderReturn::getStatus, 2)
                .set(OmsOrderReturn::getReceiveMan, adminId != null ? String.valueOf(adminId) : "admin")
                .set(OmsOrderReturn::getReceiveTime, LocalDateTime.now())
                .set(OmsOrderReturn::getReceiveRemark, "退款完成");
        update(updateWrapper);

        OmsOrder order = orderMapper.selectById(orderReturn.getOrderId());
        if (order != null && OrderStatusEnum.AFTER_SALE.getCode().equals(order.getStatus())) {
            LambdaUpdateWrapper<OmsOrder> orderUpdate = new LambdaUpdateWrapper<>();
            orderUpdate.eq(OmsOrder::getId, order.getId())
                    .set(OmsOrder::getStatus, OrderStatusEnum.COMPLETED.getCode());
            orderMapper.update(null, orderUpdate);
        }
    }
}
