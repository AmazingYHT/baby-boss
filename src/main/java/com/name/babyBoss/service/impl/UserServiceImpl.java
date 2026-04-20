package com.name.babyBoss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.name.babyBoss.dao.UserMapper;
import com.name.babyBoss.dao.NamingRecordMapper;
import com.name.babyBoss.model.entity.User;
import com.name.babyBoss.model.entity.NamingRecord;
import com.name.babyBoss.model.vo.UserVO;
import com.name.babyBoss.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务实现类
 * 提供用户登录、注册、查询等功能
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserMapper userMapper;
    private final NamingRecordMapper namingRecordMapper;

    /**
     * 用户登录或注册
     * 根据用户名或手机号查询用户，如果不存在则自动注册
     * 
     * @param usernameOrPhone 用户名或手机号
     * @return 用户实体
     */
    @Override
    public User loginOrRegister(String usernameOrPhone) {
        if (!StringUtils.hasText(usernameOrPhone)) {
            throw new IllegalArgumentException("用户名或手机号不能为空");
        }
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, usernameOrPhone)
               .or()
               .eq(User::getPhone, usernameOrPhone);
        
        User user = userMapper.selectOne(wrapper);
        
        if (user == null) {
            // 新用户注册
            user = new User();
            if (usernameOrPhone.matches("^1[3-9]\\d{9}$")) {
                user.setPhone(usernameOrPhone);
                user.setUsername(usernameOrPhone);
            } else {
                user.setUsername(usernameOrPhone);
            }
            user.setStatus(1);
            user.setLoginCount(0);
            user.setNickname(usernameOrPhone);
            userMapper.insert(user);
        }
        
        // 更新登录信息
        user.setLastLoginTime(LocalDateTime.now());
        user.setLoginCount(user.getLoginCount() + 1);
        userMapper.updateById(user);
        
        return user;
    }

    /**
     * 根据ID查询用户
     * 
     * @param id 用户ID
     * @return 用户实体
     */
    @Override
    public User getUserById(String id) {
        if (!StringUtils.hasText(id)) {
            return null;
        }
        return userMapper.selectById(id);
    }

    /**
     * 将用户实体转换为VO对象
     * 
     * @param user 用户实体
     * @return 用户VO
     */
    @Override
    public UserVO convertToVO(User user) {
        if (user == null) {
            return null;
        }
        
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setPhone(user.getPhone());
        vo.setNickname(user.getNickname());
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreateTime(user.getCreateTime());
        
        return vo;
    }

    /**
     * 获取用户的取名记录
     * 
     * @param userId 用户ID
     * @return 取名记录列表
     */
    @Override
    public List<NamingRecord> getUserNamingRecords(String userId) {
        if (!StringUtils.hasText(userId)) {
            return List.of();
        }
        
        LambdaQueryWrapper<NamingRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NamingRecord::getUserId, userId);
        // 查询未过期记录（expireTime为空或大于当前时间）
        wrapper.and(w -> w.isNull(NamingRecord::getExpireTime)
                .or()
                .gt(NamingRecord::getExpireTime, LocalDateTime.now()));
        wrapper.orderByDesc(NamingRecord::getCreateTime);
        
        return namingRecordMapper.selectList(wrapper);
    }
}
