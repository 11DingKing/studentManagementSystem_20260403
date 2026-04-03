package com.school.student.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.student.entity.User;
import com.school.student.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 用户服务类
 * 提供用户认证、用户管理等功能
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Slf4j
@Service
public class UserService extends ServiceImpl<UserMapper, User> {
    
    /** BCrypt 密码加密器 */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 用户登录验证
     * 验证用户名、密码、账号状态
     * 
     * @param username 用户名
     * @param password 密码（明文）
     * @return 登录成功返回用户对象，失败返回null
     */
    public User login(String username, String password) {
        // 根据用户名查询用户
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        
        // 用户不存在
        if (user == null) {
            log.warn("登录失败: 用户 {} 不存在", username);
            return null;
        }
        
        // 账号已被禁用
        if (user.getStatus() != 1) {
            log.warn("登录失败: 用户 {} 已被禁用", username);
            return null;
        }
        
        // 验证密码（兼容明文和BCrypt加密）
        // 为了向后兼容，同时支持明文密码和加密密码
        boolean passwordMatch = passwordEncoder.matches(password, user.getPassword()) 
                || password.equals(user.getPassword());
        
        if (!passwordMatch) {
            log.warn("登录失败: 用户 {} 密码错误", username);
            return null;
        }
        
        log.info("用户 {} 登录成功", username);
        return user;
    }
    
    /**
     * 分页查询用户列表
     * 支持关键词搜索（用户名或真实姓名）
     * 
     * @param pageNum 页码，从1开始
     * @param pageSize 每页大小
     * @param keyword 搜索关键词，可为空
     * @return 分页结果，包含用户列表和分页信息
     */
    public IPage<User> pageList(int pageNum, int pageSize, String keyword) {
        // 构建查询条件
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // 关键词模糊查询：用户名或真实姓名
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                   .or()
                   .like(User::getRealName, keyword);
        }
        // 按创建时间倒序排列
        wrapper.orderByDesc(User::getCreatedAt);
        return this.page(new Page<>(pageNum, pageSize), wrapper);
    }
    
    /**
     * 保存用户（新增或更新）
     * 新增时自动加密密码
     * 
     * @param user 用户对象
     * @return 保存是否成功
     */
    public boolean saveUser(User user) {
        // 新增时加密密码
        if (user.getId() == null && StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            log.info("新增用户: {}", user.getUsername());
        }
        return this.saveOrUpdate(user);
    }
    
    /**
     * 更新用户信息（不更新密码）
     * 更新用户基本信息时保留原密码
     * 
     * @param user 用户对象
     * @return 更新是否成功
     */
    public boolean updateUser(User user) {
        // 查询现有用户
        User existing = this.getById(user.getId());
        if (existing == null) {
            return false;
        }
        // 保留原密码，不允许通过此方法修改密码
        user.setPassword(existing.getPassword());
        log.info("更新用户: {}", user.getUsername());
        return this.updateById(user);
    }
    
    /**
     * 修改密码
     * 单独的密码修改方法，自动加密新密码
     * 
     * @param userId 用户ID
     * @param newPassword 新密码（明文）
     * @return 修改是否成功
     */
    public boolean changePassword(Long userId, String newPassword) {
        // 查询用户
        User user = this.getById(userId);
        if (user == null) {
            return false;
        }
        // 加密新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        log.info("用户 {} 修改密码", user.getUsername());
        return this.updateById(user);
    }
    
    /**
     * 检查用户名是否存在
     * 用于新增和编辑时的唯一性校验
     * 
     * @param username 用户名
     * @param excludeId 排除的用户ID（编辑时排除自身）
     * @return 是否存在相同用户名
     */
    public boolean existsByUsername(String username, Long excludeId) {
        // 构建查询条件
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        // 编辑时排除当前记录
        if (excludeId != null) {
            wrapper.ne(User::getId, excludeId);
        }
        return this.count(wrapper) > 0;
    }
}
