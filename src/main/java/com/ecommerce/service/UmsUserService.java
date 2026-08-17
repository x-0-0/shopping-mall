package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.UserLoginBySmsDTO;
import com.ecommerce.dto.UserLoginDTO;
import com.ecommerce.dto.UserQueryDTO;
import com.ecommerce.dto.UserRegisterDTO;
import com.ecommerce.dto.UserUpdateDTO;
import com.ecommerce.entity.UmsUser;
import com.ecommerce.vo.UserDetailVO;
import com.ecommerce.vo.UserInfoVO;
import com.ecommerce.vo.UserListVO;
import com.ecommerce.vo.UserLoginVO;
import com.ecommerce.vo.UserStatsVO;

import java.util.List;

public interface UmsUserService extends IService<UmsUser> {

    void register(UserRegisterDTO dto);

    UserLoginVO loginByPassword(UserLoginDTO dto);

    UserLoginVO loginBySms(UserLoginBySmsDTO dto);

    void logout();

    UserInfoVO getUserInfo();

    void updateUserInfo(UserUpdateDTO dto);

    void sendSmsCode(String phone);

    Integer getUserPoints();

    // ========== 管理员操作方法 ==========

    /**
     * 分页查询用户列表
     */
    PageResult<UserListVO> listUserPage(UserQueryDTO dto, Integer pageNum, Integer pageSize);

    /**
     * 获取用户详情
     */
    UserDetailVO getUserDetail(Long id);

    /**
     * 管理员更新用户信息
     */
    void updateUserByAdmin(Long id, UserUpdateDTO dto);

    /**
     * 启用用户
     */
    void enableUser(Long id);

    /**
     * 禁用用户
     */
    void disableUser(Long id);

    /**
     * 批量启用用户
     */
    void batchEnableUsers(List<Long> ids);

    /**
     * 批量禁用用户
     */
    void batchDisableUsers(List<Long> ids);

    /**
     * 获取用户统计数据
     */
    UserStatsVO getUserStats();

    /**
     * 调整用户积分
     */
    void adjustUserPoints(Long id, Integer points);

    /**
     * 调整用户成长值
     */
    void adjustUserGrowth(Long id, Integer growth);

    /**
     * 导出用户列表
     */
    byte[] exportUsers(UserQueryDTO dto);
}
