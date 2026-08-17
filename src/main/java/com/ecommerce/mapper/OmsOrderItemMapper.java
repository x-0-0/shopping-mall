package com.ecommerce.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.OmsOrderItem;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OmsOrderItemMapper extends BaseMapper<OmsOrderItem> {

    List<OmsOrderItem> selectByOrderId(Long orderId);
}
