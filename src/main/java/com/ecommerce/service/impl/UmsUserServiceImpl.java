package com.ecommerce.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.UserLoginBySmsDTO;
import com.ecommerce.dto.UserLoginDTO;
import com.ecommerce.dto.UserQueryDTO;
import com.ecommerce.dto.UserRegisterDTO;
import com.ecommerce.dto.UserUpdateDTO;
import com.ecommerce.entity.UmsMemberLevel;
import com.ecommerce.entity.UmsUser;
import com.ecommerce.entity.UmsUserAddress;
import com.ecommerce.entity.UmsAdmin;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.UmsMemberLevelMapper;
import com.ecommerce.mapper.UmsUserAddressMapper;
import com.ecommerce.mapper.UmsUserFavoriteMapper;
import com.ecommerce.mapper.UmsUserFootprintMapper;
import com.ecommerce.mapper.UmsUserMapper;
import com.ecommerce.mapper.UmsAdminMapper;
import com.ecommerce.mapper.SmsUserCouponMapper;
import com.ecommerce.mapper.OmsOrderMapper;
import com.ecommerce.service.UmsUserService;
import com.ecommerce.utils.JwtUtil;
import com.ecommerce.utils.PasswordUtil;
import com.ecommerce.utils.RedisUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import com.ecommerce.context.UserContext;
import com.ecommerce.vo.AddressVO;
import com.ecommerce.vo.UserDetailVO;
import com.ecommerce.vo.UserInfoVO;
import com.ecommerce.vo.UserListVO;
import com.ecommerce.vo.UserLoginVO;
import com.ecommerce.vo.UserStatsVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class UmsUserServiceImpl extends ServiceImpl<UmsUserMapper, UmsUser> implements UmsUserService {

    private static final String SMS_CODE_PREFIX = "mall:sms:code:";
    private static final String CAPTCHA_PREFIX = "mall:captcha:";
    private static final String USER_TOKEN_PREFIX = "mall:user:token:";
    private static final String ADMIN_TOKEN_PREFIX = "mall:admin:token:";
    private static final String USER_INFO_PREFIX = "mall:user:info:";
    private static final long SMS_CODE_EXPIRE = 5;
    private static final long TOKEN_EXPIRE = 7;
    private static final long USER_INFO_EXPIRE = 1;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private UmsMemberLevelMapper memberLevelMapper;

    @Resource
    private UmsUserAddressMapper userAddressMapper;

    @Resource
    private UmsUserFavoriteMapper userFavoriteMapper;

    @Resource
    private UmsUserFootprintMapper userFootprintMapper;

    @Resource
    private SmsUserCouponMapper userCouponMapper;

    @Resource
    private OmsOrderMapper orderMapper;

    @Resource
    private UmsAdminMapper adminMapper;

    @Override
    public void register(UserRegisterDTO dto) {
        LambdaQueryWrapper<UmsUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUser::getPhone, dto.getPhone());
        UmsUser existUser = getOne(wrapper);
        if (existUser != null) {
            throw new BusinessException("该手机号已注册");
        }
        if (StringUtils.hasText(dto.getUsername())) {
            LambdaQueryWrapper<UmsUser> usernameWrapper = new LambdaQueryWrapper<>();
            usernameWrapper.eq(UmsUser::getUsername, dto.getUsername());
            UmsUser usernameExist = getOne(usernameWrapper);
            if (usernameExist != null) {
                throw new BusinessException("用户名已存在");
            }
        }
        UmsUser user = new UmsUser();
        user.setPhone(dto.getPhone());
        user.setUsername(StringUtils.hasText(dto.getUsername()) ? dto.getUsername() : "user_" + dto.getPhone());
        user.setPassword(PasswordUtil.encryptPassword(dto.getPassword(), null));
        user.setStatus(1);
        user.setPoints(0);
        user.setGrowth(0);
        LambdaQueryWrapper<UmsMemberLevel> levelWrapper = new LambdaQueryWrapper<>();
        levelWrapper.orderByAsc(UmsMemberLevel::getGrowthPoint).last("LIMIT 1");
        UmsMemberLevel defaultLevel = memberLevelMapper.selectOne(levelWrapper);
        if (defaultLevel != null) {
            user.setMemberLevelId(defaultLevel.getId());
        }
        save(user);
        stringRedisTemplate.delete(SMS_CODE_PREFIX + dto.getPhone());
    }

    @Override
    public UserLoginVO loginByPassword(UserLoginDTO dto) {
        LambdaQueryWrapper<UmsUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(UmsUser::getPhone, dto.getAccount())
                .or()
                .eq(UmsUser::getUsername, dto.getAccount());
        UmsUser user = getOne(userWrapper);

        String role = "user";
        boolean isAdmin = "admin".equals(dto.getAccount());

        if (user == null && !isAdmin) {
            throw new BusinessException("账号或密码错误");
        }

        if (isAdmin) {
            LambdaQueryWrapper<UmsAdmin> adminWrapper = new LambdaQueryWrapper<>();
            adminWrapper.eq(UmsAdmin::getUsername, dto.getAccount());
            UmsAdmin admin = adminMapper.selectOne(adminWrapper);
            if (admin == null) {
                throw new BusinessException("账号或密码错误");
            }
            if (admin.getStatus() != 1) {
                throw new BusinessException("账号已被禁用");
            }
            if (!PasswordUtil.verifyPassword(dto.getPassword(), null, admin.getPassword())) {
                throw new BusinessException("账号或密码错误");
            }
            user = new UmsUser();
            user.setId(admin.getId());
            user.setUsername(admin.getUsername());
            user.setPassword(admin.getPassword());
            user.setPhone(admin.getPhone());
            user.setEmail(admin.getEmail());
            user.setNickname(admin.getNickname());
            user.setAvatar(admin.getAvatar());
            user.setStatus(admin.getStatus());
            role = "admin";
        } else {
            if (user.getStatus() != 1) {
                throw new BusinessException("账号已被禁用");
            }
            boolean valid = PasswordUtil.verifyPassword(dto.getPassword(), user.getSalt(), user.getPassword());
            if (!valid) {
                throw new BusinessException("账号或密码错误");
            }
        }
        UserLoginVO vo = buildLoginVO(user, role);
        vo.getUserInfo().setRole(role);
        return vo;
    }

    @Override
    public UserLoginVO loginBySms(UserLoginBySmsDTO dto) {
        String code = stringRedisTemplate.opsForValue().get(SMS_CODE_PREFIX + dto.getPhone());
        if (code == null || !code.equals(dto.getCode())) {
            throw new BusinessException("验证码错误或已过期");
        }
        LambdaQueryWrapper<UmsUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUser::getPhone, dto.getPhone());
        UmsUser user = getOne(wrapper);
        if (user == null) {
            throw new BusinessException("该手机号未注册");
        }
        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }
        stringRedisTemplate.delete(SMS_CODE_PREFIX + dto.getPhone());
        return buildLoginVO(user, "user");
    }

    @Override
    public void logout() {
        Long userId = UserContext.getUserId();
        stringRedisTemplate.delete(USER_TOKEN_PREFIX + userId);
        stringRedisTemplate.delete(ADMIN_TOKEN_PREFIX + userId);
        UserContext.clearUserId();
    }

    @Override
    public UserInfoVO getUserInfo() {
        Long userId = UserContext.getUserId();
        String type = UserContext.getTokenType();
        
        String cacheKey = USER_INFO_PREFIX + userId + ":" + type;
        Object cacheObj = redisUtil.get(cacheKey);
        if (cacheObj != null) {
            String jsonStr = JSON.toJSONString(cacheObj);
            return JSON.parseObject(jsonStr, UserInfoVO.class);
        }
        
        UserInfoVO vo;
        
        if ("admin".equals(type)) {
            UmsAdmin admin = adminMapper.selectById(userId);
            if (admin != null) {
                vo = new UserInfoVO();
                BeanUtils.copyProperties(admin, vo);
                vo.setRole("admin");
                redisUtil.set(cacheKey, vo, USER_INFO_EXPIRE, TimeUnit.HOURS);
                return vo;
            }
            throw new BusinessException("管理员不存在");
        }
        
        UmsUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        vo = new UserInfoVO();
        BeanUtils.copyProperties(user, vo);
        vo.setRole("user");
        if (user.getMemberLevelId() != null) {
            UmsMemberLevel memberLevel = memberLevelMapper.selectById(user.getMemberLevelId());
            if (memberLevel != null) {
                vo.setMemberLevelName(memberLevel.getName());
            }
        }
        
        redisUtil.set(cacheKey, vo, USER_INFO_EXPIRE, TimeUnit.HOURS);
        return vo;
    }

    @Override
    public void updateUserInfo(UserUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        LambdaUpdateWrapper<UmsUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UmsUser::getId, userId);
        if (dto.getNickname() != null) {
            wrapper.set(UmsUser::getNickname, dto.getNickname());
        }
        if (dto.getAvatar() != null) {
            wrapper.set(UmsUser::getAvatar, dto.getAvatar());
        }
        if (dto.getGender() != null) {
            wrapper.set(UmsUser::getGender, dto.getGender());
        }
        if (dto.getBirthday() != null) {
            wrapper.set(UmsUser::getBirthday, dto.getBirthday());
        }
        if (dto.getEmail() != null) {
            wrapper.set(UmsUser::getEmail, dto.getEmail());
        }
        if (dto.getCity() != null) {
            wrapper.set(UmsUser::getCity, dto.getCity());
        }
        if (dto.getJob() != null) {
            wrapper.set(UmsUser::getJob, dto.getJob());
        }
        if (dto.getSignature() != null) {
            wrapper.set(UmsUser::getSignature, dto.getSignature());
        }
        update(wrapper);

        String cacheKey = USER_INFO_PREFIX + userId + ":user";
        redisUtil.del(cacheKey);
    }

    @Override
    public void sendSmsCode(String phone) {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        stringRedisTemplate.opsForValue().set(SMS_CODE_PREFIX + phone, code.toString(), SMS_CODE_EXPIRE, TimeUnit.MINUTES);
    }

    @Override
    public Integer getUserPoints() {
        Long userId = UserContext.getUserId();
        UmsUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user.getPoints();
    }

    private UserLoginVO buildLoginVO(UmsUser user, String role) {
        String tokenType = "admin".equals(role) ? "admin" : "user";
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), tokenType);
        String redisKey = "admin".equals(role) ? ADMIN_TOKEN_PREFIX + user.getId() : USER_TOKEN_PREFIX + user.getId();
        stringRedisTemplate.opsForValue().set(redisKey, token, TOKEN_EXPIRE, TimeUnit.DAYS);
        UserLoginVO vo = new UserLoginVO();
        vo.setToken(token);
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfoVO);
        if (user.getMemberLevelId() != null) {
            UmsMemberLevel memberLevel = memberLevelMapper.selectById(user.getMemberLevelId());
            if (memberLevel != null) {
                userInfoVO.setMemberLevelName(memberLevel.getName());
            }
        }
        vo.setUserInfo(userInfoVO);
        return vo;
    }

    // ========== 管理员操作方法实现 ==========

    @Override
    public PageResult<UserListVO> listUserPage(UserQueryDTO dto, Integer pageNum, Integer pageSize) {
        Page<UserListVO> page = new Page<>(pageNum, pageSize);
        IPage<UserListVO> result = baseMapper.selectUserList(page, dto);
        return PageResult.of(result.getRecords(), result.getTotal(), pageNum, pageSize);
    }

    @Override
    public UserDetailVO getUserDetail(Long id) {
        UmsUser user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        UserDetailVO vo = new UserDetailVO();
        BeanUtils.copyProperties(user, vo);

        // 会员等级名称
        if (user.getMemberLevelId() != null) {
            UmsMemberLevel memberLevel = memberLevelMapper.selectById(user.getMemberLevelId());
            if (memberLevel != null) {
                vo.setMemberLevelName(memberLevel.getName());
            }
        }

        // 订单统计
        LambdaQueryWrapper<com.ecommerce.entity.OmsOrder> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(com.ecommerce.entity.OmsOrder::getUserId, id)
                    .eq(com.ecommerce.entity.OmsOrder::getDeleted, 0);
        vo.setOrderCount(Math.toIntExact(orderMapper.selectCount(orderWrapper)));

        LambdaQueryWrapper<com.ecommerce.entity.OmsOrder> amountWrapper = new LambdaQueryWrapper<>();
        amountWrapper.eq(com.ecommerce.entity.OmsOrder::getUserId, id)
                    .eq(com.ecommerce.entity.OmsOrder::getDeleted, 0)
                    .eq(com.ecommerce.entity.OmsOrder::getStatus, 4);
        List<com.ecommerce.entity.OmsOrder> completedOrders = orderMapper.selectList(amountWrapper);
        BigDecimal totalAmount = completedOrders.stream()
                .map(com.ecommerce.entity.OmsOrder::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalAmount(totalAmount);

        // 优惠券数量
        LambdaQueryWrapper<com.ecommerce.entity.SmsUserCoupon> couponWrapper = new LambdaQueryWrapper<>();
        couponWrapper.eq(com.ecommerce.entity.SmsUserCoupon::getUserId, id)
                    .eq(com.ecommerce.entity.SmsUserCoupon::getStatus, 0);
        vo.setCouponCount(Math.toIntExact(userCouponMapper.selectCount(couponWrapper)));

        // 收藏数量
        LambdaQueryWrapper<com.ecommerce.entity.UmsUserFavorite> favoriteWrapper = new LambdaQueryWrapper<>();
        favoriteWrapper.eq(com.ecommerce.entity.UmsUserFavorite::getUserId, id);
        vo.setFavoriteCount(Math.toIntExact(userFavoriteMapper.selectCount(favoriteWrapper)));

        // 足迹数量
        LambdaQueryWrapper<com.ecommerce.entity.UmsUserFootprint> footprintWrapper = new LambdaQueryWrapper<>();
        footprintWrapper.eq(com.ecommerce.entity.UmsUserFootprint::getUserId, id);
        vo.setFootprintCount(Math.toIntExact(userFootprintMapper.selectCount(footprintWrapper)));

        // 收货地址列表
        LambdaQueryWrapper<UmsUserAddress> addressWrapper = new LambdaQueryWrapper<>();
        addressWrapper.eq(UmsUserAddress::getUserId, id)
                    .eq(UmsUserAddress::getDeleted, 0)
                    .orderByDesc(UmsUserAddress::getIsDefault);
        List<UmsUserAddress> addresses = userAddressMapper.selectList(addressWrapper);
        List<AddressVO> addressVOList = new ArrayList<>();
        for (UmsUserAddress address : addresses) {
            AddressVO addressVO = new AddressVO();
            BeanUtils.copyProperties(address, addressVO);
            addressVOList.add(addressVO);
        }
        vo.setAddressList(addressVOList);

        return vo;
    }

    @Override
    public void updateUserByAdmin(Long id, UserUpdateDTO dto) {
        UmsUser user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        UmsUser updateUser = new UmsUser();
        updateUser.setId(id);
        updateUser.setNickname(dto.getNickname());
        updateUser.setAvatar(dto.getAvatar());
        updateUser.setGender(dto.getGender());
        updateUser.setBirthday(dto.getBirthday());
        updateUser.setEmail(dto.getEmail());
        updateUser.setPhone(dto.getPhone());

        updateById(updateUser);
    }

    @Override
    public void enableUser(Long id) {
        UmsUser user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        LambdaUpdateWrapper<UmsUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UmsUser::getId, id)
               .set(UmsUser::getStatus, 1);
        update(wrapper);
    }

    @Override
    public void disableUser(Long id) {
        UmsUser user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        LambdaUpdateWrapper<UmsUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UmsUser::getId, id)
               .set(UmsUser::getStatus, 0);
        update(wrapper);
    }

    @Override
    public void batchEnableUsers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        LambdaUpdateWrapper<UmsUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(UmsUser::getId, ids)
               .set(UmsUser::getStatus, 1);
        update(wrapper);
    }

    @Override
    public void batchDisableUsers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        LambdaUpdateWrapper<UmsUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(UmsUser::getId, ids)
               .set(UmsUser::getStatus, 0);
        update(wrapper);
    }

    @Override
    public UserStatsVO getUserStats() {
        return baseMapper.selectUserStats();
    }

    @Override
    public void adjustUserPoints(Long id, Integer points) {
        UmsUser user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        LambdaUpdateWrapper<UmsUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UmsUser::getId, id)
               .set(UmsUser::getPoints, points);
        update(wrapper);
    }

    @Override
    public void adjustUserGrowth(Long id, Integer growth) {
        UmsUser user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        LambdaUpdateWrapper<UmsUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UmsUser::getId, id)
               .set(UmsUser::getGrowth, growth);
        update(wrapper);
    }

    @Override
    public byte[] exportUsers(UserQueryDTO dto) {
        Page<UserListVO> page = new Page<>(1, Integer.MAX_VALUE);
        IPage<UserListVO> result = baseMapper.selectUserList(page, dto);
        List<UserListVO> userList = result.getRecords();

        for (UserListVO vo : userList) {
            if (vo.getMemberLevelId() != null) {
                UmsMemberLevel memberLevel = memberLevelMapper.selectById(vo.getMemberLevelId());
                if (memberLevel != null) {
                    vo.setMemberLevelName(memberLevel.getName());
                }
            }
        }

        cn.hutool.poi.excel.ExcelWriter writer = cn.hutool.poi.excel.ExcelUtil.getWriter(true);

        writer.writeRow(java.util.Arrays.asList("用户ID", "用户名", "昵称", "手机号", "邮箱", "性别", "会员等级", "积分", "成长值", "状态", "注册时间"));

        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (UserListVO user : userList) {
            String genderText = user.getGender() == 1 ? "男" : (user.getGender() == 2 ? "女" : "未知");
            String statusText = user.getStatus() == 1 ? "启用" : "禁用";
            String memberLevelName = user.getMemberLevelName() != null ? user.getMemberLevelName() : "普通会员";
            String createTimeText = user.getCreateTime() != null ? user.getCreateTime().format(formatter) : "";

            writer.writeRow(java.util.Arrays.asList(
                    user.getId(),
                    user.getUsername() != null ? user.getUsername() : "",
                    user.getNickname() != null ? user.getNickname() : "",
                    user.getPhone() != null ? user.getPhone() : "",
                    user.getEmail() != null ? user.getEmail() : "",
                    genderText,
                    memberLevelName,
                    user.getPoints() != null ? user.getPoints() : 0,
                    user.getGrowth() != null ? user.getGrowth() : 0,
                    statusText,
                    createTimeText
            ));
        }

        java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
        writer.flush(outputStream);
        writer.close();
        return outputStream.toByteArray();
    }
}
