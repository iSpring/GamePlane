package com.gameplane.service;

import com.gameplane.entity.User;
import com.gameplane.vo.AuthVo;
import com.gameplane.vo.RegisterVo;
import com.gameplane.vo.ResetPasswordVo;

import java.util.Optional;

/**
 * 用户服务接口
 * 定义用户注册、登录、激活等核心业务逻辑
 */
public interface UserService {
    
    /**
     * 用户注册
     * @param registerVo 注册信息
     * @return 注册结果
     */
    User register(RegisterVo registerVo);
    
    /**
     * 用户登录
     * @param authVo 登录信息
     * @return 登录用户
     */
    User login(AuthVo authVo);
    
    /**
     * 激活用户账户
     * @param activationCode 激活码
     * @return 激活结果
     */
    boolean activateUser(String activationCode);
    
    /**
     * 发送激活邮件
     * @param user 用户信息
     * @return 发送结果
     */
    boolean sendActivationEmail(User user);
    
    /**
     * 发送重置密码邮件
     * @param email 邮箱
     * @return 发送结果
     */
    boolean sendResetPasswordEmail(String email);
    
    /**
     * 重置密码
     * @param resetPasswordVo 重置密码信息
     * @return 重置结果
     */
    boolean resetPassword(ResetPasswordVo resetPasswordVo);
    
    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户信息
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     * @param email 邮箱
     * @return 用户信息
     */
    Optional<User> findByEmail(String email);
    
    /**
     * 更新用户登录信息
     * @param user 用户信息
     * @param ip 登录IP
     * @return 更新后的用户
     */
    User updateLoginInfo(User user, String ip);
    
    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     * @param email 邮箱
     * @return 是否存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 检查手机号码是否存在
     * @param phone 手机号码
     * @return 是否存在
     */
    boolean existsByPhone(String phone);
}
