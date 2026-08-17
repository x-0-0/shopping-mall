package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.*;
import com.ecommerce.entity.OmsOrder;
import com.ecommerce.vo.*;

import java.util.List;

public interface OmsOrderService extends IService<OmsOrder> {

    OrderConfirmVO confirmOrder(OrderCreateDTO dto);

    OrderCreateResultVO createOrder(OrderCreateDTO dto);

    OrderDetailVO getOrderDetail(Long orderId);

    PageResult<OrderListVO> listUserOrders(OrderQueryDTO dto);

    void cancelOrder(Long orderId, String reason);

    void confirmReceive(Long orderId);

    void paySuccess(String orderNo);

    String generateOrderToken();

    PageResult<OrderDetailVO> listPage(OrderQueryDTO dto);

    OrderDetailVO getDetail(Long id);

    void delivery(OrderDeliveryDTO dto);

    void closeOrder(Long id);

    void batchDelivery(List<OrderDeliveryDTO> list);

    void timeoutCancelOrder(Long orderId);

    OrderStatsVO getOrderStats();

    OrderStatsVO getUserOrderStats();

    void adminConfirmReceive(Long id);

    byte[] exportOrders(OrderQueryDTO dto);
}
