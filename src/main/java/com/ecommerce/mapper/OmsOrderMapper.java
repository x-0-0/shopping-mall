package com.ecommerce.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.dto.OrderQueryDTO;
import com.ecommerce.entity.OmsOrder;
import com.ecommerce.vo.OrderDetailVO;
import com.ecommerce.vo.OrderListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OmsOrderMapper extends BaseMapper<OmsOrder> {

    IPage<OrderListVO> selectUserOrderPage(Page<OrderListVO> page, @Param("userId") Long userId, @Param("status") Integer status);

    IPage<OrderDetailVO> selectAdminOrderPage(Page<OrderDetailVO> page, @Param("query") OrderQueryDTO query);

    OrderDetailVO selectOrderDetailById(@Param("id") Long id);
}
