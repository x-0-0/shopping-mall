package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.OmsOrderItem;
import com.ecommerce.mapper.OmsOrderItemMapper;
import com.ecommerce.service.OmsOrderItemService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OmsOrderItemServiceImpl extends ServiceImpl<OmsOrderItemMapper, OmsOrderItem> implements OmsOrderItemService {

    @Override
    public List<OmsOrderItem> listByOrderId(Long orderId) {
        LambdaQueryWrapper<OmsOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrderItem::getOrderId, orderId);
        return list(wrapper);
    }

    @Override
    public void addBatch(List<OmsOrderItem> list) {
        saveBatch(list);
    }
}
