package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.OrderQueryDTO;
import com.ecommerce.dto.OrderReturnApplyDTO;
import com.ecommerce.dto.OrderReturnHandleDTO;
import com.ecommerce.entity.OmsOrderReturn;
import com.ecommerce.vo.OrderReturnVO;

public interface OmsOrderReturnService extends IService<OmsOrderReturn> {

    void applyReturn(OrderReturnApplyDTO dto);

    PageResult<OrderReturnVO> listUserReturns(Integer pageNum, Integer pageSize);

    OrderReturnVO getReturnDetail(Long id);

    void cancelReturn(Long id);

    PageResult<OrderReturnVO> listPage(OrderQueryDTO dto);

    OrderReturnVO getDetail(Long id);

    void agreeReturn(OrderReturnHandleDTO dto);

    void rejectReturn(OrderReturnHandleDTO dto);

    void completeRefund(Long id);
}
