package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.UmsMemberLevel;
import com.ecommerce.entity.UmsUser;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.UmsMemberLevelMapper;
import com.ecommerce.mapper.UmsUserMapper;
import com.ecommerce.service.UmsMemberLevelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class UmsMemberLevelServiceImpl extends ServiceImpl<UmsMemberLevelMapper, UmsMemberLevel> implements UmsMemberLevelService {

    @Resource
    private UmsMemberLevelMapper levelMapper;

    @Resource
    private UmsUserMapper userMapper;

    @Override
    public List<UmsMemberLevel> listAll() {
        LambdaQueryWrapper<UmsMemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsMemberLevel::getDeleted, 0);
        wrapper.orderByAsc(UmsMemberLevel::getGrowthPoint);
        return levelMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(UmsMemberLevel level) {
        LambdaQueryWrapper<UmsMemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsMemberLevel::getName, level.getName())
                .eq(UmsMemberLevel::getDeleted, 0);
        if (levelMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("会员等级名称已存在");
        }
        levelMapper.insert(level);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLevel(UmsMemberLevel level) {
        UmsMemberLevel exist = levelMapper.selectById(level.getId());
        if (exist == null || exist.getDeleted() == 1) {
            throw new BusinessException("会员等级不存在");
        }
        levelMapper.updateById(level);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        UmsMemberLevel level = levelMapper.selectById(id);
        if (level == null || level.getDeleted() == 1) {
            throw new BusinessException("会员等级不存在");
        }

        LambdaQueryWrapper<UmsUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(UmsUser::getMemberLevelId, id)
                .eq(UmsUser::getDeleted, 0);
        if (userMapper.selectCount(userWrapper) > 0) {
            throw new BusinessException("该会员等级存在关联用户，无法删除");
        }

        LambdaUpdateWrapper<UmsMemberLevel> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UmsMemberLevel::getId, id).set(UmsMemberLevel::getDeleted, 1);
        levelMapper.update(null, updateWrapper);
    }
}