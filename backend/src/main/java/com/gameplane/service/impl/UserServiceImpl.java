package com.gameplane.service.impl;

import com.gameplane.entity.User;
import com.gameplane.repository.UserRepository;
import com.gameplane.service.UserService;
import com.gameplane.vo.AuthVo;
import com.gameplane.vo.RegisterVo;
import com.gameplane.vo.ResetPasswordVo;
import com.gameplane.util.JwtUtil;
import com.gameplane.util.MailUtil;
import com.gameplane.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import javax.validation.ValidationException;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 用户服务实现类
 * 实现用户注册、登录、激活等核心业务逻辑
 */
@Slf4j
@Service
@Transactional
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private MailUtil mailUtil;
    
    /**
     * 用户注册
     */
    @Override
    public User register(RegisterVo registerVo) {
        // 数据合法性校验
        validateRegisterData(registerVo);
        
        // 验证密码一致性
        Assert.isTrue(registerVo.getPassword().equals(registerVo.getConfirmPassword()), 
                     "两次输入的密码不一致");
        
        // 检查用户名是否存在
        Assert.isTrue(!existsByUsername(registerVo.getUsername()), 
                     "用户名已存在");
        
        // 检查邮箱是否存在
        Assert.isTrue(!existsByEmail(registerVo.getEmail()), 
                     "邮箱已存在");
        
        // 检查手机号码是否存在
        Assert.isTrue(!existsByPhone(registerVo.getPhone()), 
                     "手机号码已存在");
        
        // 创建用户对象
        User user = new User();
        BeanUtils.copyProperties(registerVo, user);
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // 生成激活码
        String activationCode = RandomUtil.generateActivationCode();
        user.setActivationCode(activationCode);
        
        // 设置激活码过期时间（24小时）
        user.setActivationExpireTime(LocalDateTime.now().plusHours(24));
        
        // 保存用户
        User savedUser = userRepository.save(user);
        
        // 发送激活邮件
        try {
            sendActivationEmail(savedUser);
        } catch (Exception e) {
            log.error("发送激活邮件失败: {}", e.getMessage());
            // 可以考虑回滚事务或标记邮件发送失败
        }
        
        return savedUser;
    }
    
    /**
     * 用户登录
     */
    @Override
    public User login(AuthVo authVo) {
        // 数据合法性校验
        validateLoginData(authVo);
        
        // 根据用户名查找用户
        Optional<User> userOptional = findByUsername(authVo.getUsername());
        Assert.isTrue(userOptional.isPresent(), "用户名不存在");
        
        User user = userOptional.get();
        
        // 检查用户是否激活
        Assert.isTrue(user.getActive() == 1, "用户尚未激活，请先激活邮箱");
        
        // 检查用户是否禁用
        Assert.isTrue(user.getStatus() == 1, "用户已被禁用，请联系管理员");
        
        // 验证密码
        Assert.isTrue(passwordEncoder.matches(authVo.getPassword(), user.getPassword()), 
                     "密码不正确");
        
        return user;
    }
    
    /**
     * 激活用户账户
     */
    @Override
    public boolean activateUser(String activationCode) {
        // 根据激活码查找用户
        Optional<User> userOptional = userRepository.findByActivationCode(activationCode);
        if (!userOptional.isPresent()) {
            return false;
        }
        
        User user = userOptional.get();
        
        // 检查激活码是否过期
        if (user.getActivationExpireTime().isBefore(LocalDateTime.now())) {
            return false;
        }
        
        // 激活用户
        user.setActive(1);
        user.setActivationCode(null);
        user.setActivationExpireTime(null);
        userRepository.save(user);
        
        return true;
    }
    
    /**
     * 发送激活邮件
     */
    @Override
    public boolean sendActivationEmail(User user) {
        String subject = "GamePlane账户激活";
        String activationUrl = "http://localhost:8080/api/auth/activate?code=" + user.getActivationCode();
        String content = "<html><body>" +
                "<h3>欢迎注册GamePlane！</h3>" +
                "<p>请点击以下链接激活您的账户：</p>" +
                "<a href='" + activationUrl + "'>" + activationUrl + "</a>" +
                "<p>链接有效期为24小时，过期后请重新注册。</p>" +
                "<p>如果您没有注册过GamePlane，请忽略此邮件。</p>" +
                "</body></html>";
        
        return mailUtil.sendHtmlMail(user.getEmail(), subject, content);
    }
    
    /**
     * 发送重置密码邮件
     */
    @Override
    public boolean sendResetPasswordEmail(String email) {
        Optional<User> userOptional = findByEmail(email);
        if (!userOptional.isPresent()) {
            return false;
        }
        
        User user = userOptional.get();
        
        // 生成重置密码令牌
        String resetToken = jwtUtil.generateResetPasswordToken(user.getUsername());
        String resetUrl = "http://localhost:8080/api/auth/reset-password?token=" + resetToken;
        
        String subject = "GamePlane密码重置";
        String content = "<html><body>" +
                "<h3>GamePlane密码重置</h3>" +
                "<p>请点击以下链接重置您的密码：</p>" +
                "<a href='" + resetUrl + "'>" + resetUrl + "</a>" +
                "<p>链接有效期为1小时，过期后请重新申请。</p>" +
                "<p>如果您没有申请重置密码，请忽略此邮件。</p>" +
                "</body></html>";
        
        return mailUtil.sendHtmlMail(user.getEmail(), subject, content);
    }
    
    /**
     * 重置密码
     */
    @Override
    public boolean resetPassword(ResetPasswordVo resetPasswordVo) {
        // 数据合法性校验
        validateResetPasswordData(resetPasswordVo);
        
        // 验证密码一致性
        Assert.isTrue(resetPasswordVo.getPassword().equals(resetPasswordVo.getConfirmPassword()), 
                     "两次输入的密码不一致");
        
        // 验证令牌
        String username = jwtUtil.getUsernameFromResetToken(resetPasswordVo.getToken());
        if (username == null) {
            return false;
        }
        
        Optional<User> userOptional = findByUsername(username);
        if (!userOptional.isPresent()) {
            return false;
        }
        
        User user = userOptional.get();
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(resetPasswordVo.getPassword()));
        userRepository.save(user);
        
        return true;
    }
    
    /**
     * 根据用户名查找用户
     */
    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * 根据邮箱查找用户
     */
    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    /**
     * 更新用户登录信息
     */
    @Override
    public User updateLoginInfo(User user, String ip) {
        user.setLastLoginTime(user.getCurrentLoginTime());
        user.setLastLoginIp(user.getCurrentLoginIp());
        user.setCurrentLoginTime(LocalDateTime.now());
        user.setCurrentLoginIp(ip);
        user.setLoginCount(user.getLoginCount() + 1);
        
        return userRepository.save(user);
    }
    
    /**
     * 检查用户名是否存在
     */
    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    /**
     * 检查邮箱是否存在
     */
    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    /**
     * 检查手机号码是否存在
     */
    @Override
    public boolean existsByPhone(String phone) {
        return userRepository.existsByPhone(phone);
    }
    
    /**
     * 验证注册数据合法性
     */
    private void validateRegisterData(RegisterVo registerVo) {
        // 用户名校验
        if (!StringUtils.hasText(registerVo.getUsername())) {
            throw new ValidationException("用户名不能为空");
        }
        if (registerVo.getUsername().length() < 4 || registerVo.getUsername().length() > 20) {
            throw new ValidationException("用户名长度必须在4-20个字符之间");
        }
        if (!registerVo.getUsername().matches("^[a-zA-Z0-9_]+$")) {
            throw new ValidationException("用户名只能包含字母、数字和下划线");
        }
        
        // 密码校验
        if (!StringUtils.hasText(registerVo.getPassword())) {
            throw new ValidationException("密码不能为空");
        }
        if (registerVo.getPassword().length() < 8 || registerVo.getPassword().length() > 20) {
            throw new ValidationException("密码长度必须在8-20个字符之间");
        }
        if (!registerVo.getPassword().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$")) {
            throw new ValidationException("密码必须包含大小写字母、数字和特殊字符");
        }
        
        // 确认密码校验
        if (!StringUtils.hasText(registerVo.getConfirmPassword())) {
            throw new ValidationException("确认密码不能为空");
        }
        
        // 邮箱校验
        if (!StringUtils.hasText(registerVo.getEmail())) {
            throw new ValidationException("邮箱不能为空");
        }
        if (!registerVo.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new ValidationException("邮箱格式不正确");
        }
        
        // 手机号码校验
        if (!StringUtils.hasText(registerVo.getPhone())) {
            throw new ValidationException("手机号码不能为空");
        }
        if (!registerVo.getPhone().matches("^1[3-9]\\d{9}$")) {
            throw new ValidationException("手机号码格式不正确");
        }
        
        // 验证码校验
        if (!StringUtils.hasText(registerVo.getCaptcha())) {
            throw new ValidationException("验证码不能为空");
        }
        if (registerVo.getCaptcha().length() != 6) {
            throw new ValidationException("验证码长度必须为6位");
        }
    }
    
    /**
     * 验证登录数据合法性
     */
    private void validateLoginData(AuthVo authVo) {
        // 用户名校验
        if (!StringUtils.hasText(authVo.getUsername())) {
            throw new ValidationException("用户名不能为空");
        }
        if (authVo.getUsername().length() < 4 || authVo.getUsername().length() > 20) {
            throw new ValidationException("用户名长度必须在4-20个字符之间");
        }
        
        // 密码校验
        if (!StringUtils.hasText(authVo.getPassword())) {
            throw new ValidationException("密码不能为空");
        }
        if (authVo.getPassword().length() < 8 || authVo.getPassword().length() > 20) {
            throw new ValidationException("密码长度必须在8-20个字符之间");
        }
        
        // 验证码校验
        if (!StringUtils.hasText(authVo.getCaptcha())) {
            throw new ValidationException("验证码不能为空");
        }
        if (authVo.getCaptcha().length() != 6) {
            throw new ValidationException("验证码长度必须为6位");
        }
    }
    
    /**
     * 验证重置密码数据合法性
     */
    private void validateResetPasswordData(ResetPasswordVo resetPasswordVo) {
        // 重置令牌校验
        if (!StringUtils.hasText(resetPasswordVo.getToken())) {
            throw new ValidationException("重置令牌不能为空");
        }
        
        // 新密码校验
        if (!StringUtils.hasText(resetPasswordVo.getPassword())) {
            throw new ValidationException("新密码不能为空");
        }
        if (resetPasswordVo.getPassword().length() < 8 || resetPasswordVo.getPassword().length() > 20) {
            throw new ValidationException("新密码长度必须在8-20个字符之间");
        }
        if (!resetPasswordVo.getPassword().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$")) {
            throw new ValidationException("新密码必须包含大小写字母、数字和特殊字符");
        }
        
        // 确认新密码校验
        if (!StringUtils.hasText(resetPasswordVo.getConfirmPassword())) {
            throw new ValidationException("确认新密码不能为空");
        }
    }
}
