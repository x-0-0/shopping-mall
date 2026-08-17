package com.ecommerce.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.UmsUserCart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UmsUserCartMapper extends BaseMapper<UmsUserCart> {

    @Update("UPDATE ums_user_cart SET quantity = quantity + #{quantity} WHERE id = #{id}")
    int increaseQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Update("UPDATE ums_user_cart SET checked = #{checked} WHERE user_id = #{userId}")
    int updateAllChecked(@Param("userId") Long userId, @Param("checked") Integer checked);
}