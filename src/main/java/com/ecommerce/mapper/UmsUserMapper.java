package com.ecommerce.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.dto.UserQueryDTO;
import com.ecommerce.entity.UmsUser;
import com.ecommerce.vo.UserListVO;
import com.ecommerce.vo.UserStatsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UmsUserMapper extends BaseMapper<UmsUser> {

    /**
     * 分页查询用户列表
     */
    IPage<UserListVO> selectUserList(Page<UserListVO> page, @Param("query") UserQueryDTO query);

    /**
     * 获取用户统计数据
     */
    UserStatsVO selectUserStats();
}
