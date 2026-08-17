package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.entity.OmsOrderItem;

import java.util.List;

public interface OmsOrderItemService extends IService<OmsOrderItem> {

    List<OmsOrderItem> listByOrderId(Long orderId);

    void addBatch(List<OmsOrderItem> list);
}
