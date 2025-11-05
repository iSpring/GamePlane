package com.gameplane.repository;

import com.gameplane.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户数据访问接口
 * 继承JpaRepository，提供基本的CRUD操作
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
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
     * 根据手机号码查找用户
     * @param phone 手机号码
     * @return 用户信息
     */
    Optional<User> findByPhone(String phone);
    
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
    
    /**
     * 根据激活码查找用户
     * @param activationCode 激活码
     * @return 用户信息
     */
    Optional<User> findByActivationCode(String activationCode);
}
