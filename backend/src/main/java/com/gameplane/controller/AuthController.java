package com.gameplane.controller;

import com.gameplane.entity.User;
import com.gameplane.service.UserService;
import com.gameplane.util.JwtUtil;
import com.gameplane.vo.AuthVo;
import com.gameplane.vo.RegisterVo;
import com.gameplane.vo.ResetPasswordVo;
import com.gameplane.vo.TokenVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 用户认证控制器
 * 处理用户注册、登录、激活、密码重置等API请求
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Api(tags = "用户认证接口")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户注册
     * @param registerVo 注册信息
     * @return 注册结果
     */
    @PostMapping("/register")
    @ApiOperation("用户注册")
    public ResponseEntity<Map<String, Object>> register(
            @ApiParam("注册信息") @Valid @RequestBody RegisterVo registerVo) {
        
        log.info("用户注册请求: {}", registerVo.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 执行注册
            User user = userService.register(registerVo);
            
            result.put("success", true);
            result.put("message", "注册成功，请检查邮箱进行激活");
            result.put("user", user);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("用户注册失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }
    
    /**
     * 用户登录
     * @param authVo 登录信息
     * @param request 请求对象
     * @return 登录结果（包含JWT令牌）
     */
    @PostMapping("/login")
    @ApiOperation("用户登录")
    public ResponseEntity<Map<String, Object>> login(
            @ApiParam("登录信息") @Valid @RequestBody AuthVo authVo,
            HttpServletRequest request) {
        
        log.info("用户登录请求: {}", authVo.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 认证用户
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authVo.getUsername(),
                            authVo.getPassword()
                    )
            );
            
            // 设置认证上下文
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // 生成令牌
            String username = authVo.getUsername();
            String accessToken = jwtUtil.generateToken(userDetailsService.loadUserByUsername(username));
            String refreshToken = jwtUtil.generateRefreshToken(userDetailsService.loadUserByUsername(username));
            
            // 获取登录IP
            String ip = getClientIp(request);
            
            // 更新用户登录信息
            Optional<User> userOptional = userService.findByUsername(username);
            if (userOptional.isPresent()) {
                userService.updateLoginInfo(userOptional.get(), ip);
            }
            
            // 构建响应
            TokenVo tokenVo = new TokenVo(accessToken, refreshToken, 
                jwtUtil.getExpirationDateFromToken(accessToken).getTime() / 1000,
                jwtUtil.getExpirationDateFromToken(refreshToken).getTime() / 1000);
            
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("token", tokenVo);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("用户登录失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
        }
    }
    
    /**
     * 激活用户账户
     * @param code 激活码
     * @return 激活结果
     */
    @GetMapping("/activate")
    @ApiOperation("激活用户账户")
    public ResponseEntity<Map<String, Object>> activate(" +
            "@ApiParam("激活码") @RequestParam String code) {
        
        log.info("用户激活请求: {}", code);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean activated = userService.activateUser(code);
            
            if (activated) {
                result.put("success", true);
                result.put("message", "账户激活成功");
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "激活码无效或已过期");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
            }
        } catch (Exception e) {
            log.error("用户激活失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", "账户激活失败");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 发送重置密码邮件
     * @param email 邮箱
     * @return 发送结果
     */
    @PostMapping("/send-reset-email")
    @ApiOperation("发送重置密码邮件")
    public ResponseEntity<Map<String, Object>> sendResetEmail(
            @ApiParam("邮箱") @RequestParam String email) {
        
        log.info("发送重置密码邮件请求: {}", email);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean sent = userService.sendResetPasswordEmail(email);
            
            // 无论邮箱是否存在，都返回相同的提示信息，避免信息泄露
            result.put("success", true);
            result.put("message", "如果邮箱存在，重置密码邮件已发送");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("发送重置密码邮件失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", "发送重置密码邮件失败");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 重置密码
     * @param resetPasswordVo 重置密码信息
     * @return 重置结果
     */
    @PostMapping("/reset-password")
    @ApiOperation("重置密码")
    public ResponseEntity<Map<String, Object>> resetPassword(
            @ApiParam("重置密码信息") @Valid @RequestBody ResetPasswordVo resetPasswordVo) {
        
        log.info("重置密码请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean reset = userService.resetPassword(resetPasswordVo);
            
            if (reset) {
                result.put("success", true);
                result.put("message", "密码重置成功");
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "重置令牌无效或已过期");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
            }
        } catch (Exception e) {
            log.error("重置密码失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", "重置密码失败");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 刷新访问令牌
     * @param refreshToken 刷新令牌
     * @return 新的访问令牌
     */
    @PostMapping("/refresh-token")
    @ApiOperation("刷新访问令牌")
    public ResponseEntity<Map<String, Object>> refreshToken(
            @ApiParam("刷新令牌") @RequestParam String refreshToken) {
        
        log.info("刷新访问令牌请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取用户名
            String username = jwtUtil.getUsernameFromToken(refreshToken);
            
            // 验证令牌
            if (username != null && jwtUtil.validateToken(refreshToken, userDetailsService.loadUserByUsername(username))) {
                // 生成新的访问令牌
                String newAccessToken = jwtUtil.refreshAccessToken(refreshToken, userDetailsService.loadUserByUsername(username));
                
                result.put("success", true);
                result.put("message", "令牌刷新成功");
                result.put("accessToken", newAccessToken);
                result.put("expiresIn", jwtUtil.getExpirationDateFromToken(newAccessToken).getTime() / 1000);
                
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "刷新令牌无效或已过期");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
            }
        } catch (Exception e) {
            log.error("刷新访问令牌失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", "刷新访问令牌失败");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 退出登录
     * @param request 请求对象
     * @return 退出结果
     */
    @PostMapping("/logout")
    @ApiOperation("退出登录")
    public ResponseEntity<Map<String, Object>> logout(HttpServletRequest request) {
        
        log.info("用户退出登录请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 清除认证上下文
            SecurityContextHolder.clearContext();
            
            // 可以在这里添加其他退出逻辑，如清除缓存、记录日志等
            
            result.put("success", true);
            result.put("message", "退出登录成功");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("用户退出登录失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", "退出登录失败");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 获取当前用户信息
     * @param request 请求对象
     * @return 当前用户信息
     */
    @GetMapping("/current-user")
    @ApiOperation("获取当前用户信息")
    public ResponseEntity<Map<String, Object>> getCurrentUser(HttpServletRequest request) {
        
        log.info("获取当前用户信息请求");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 从请求头中获取令牌
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                
                // 获取用户名
                String username = jwtUtil.getUsernameFromToken(token);
                
                // 根据用户名获取用户信息
                Optional<User> userOptional = userService.findByUsername(username);
                if (userOptional.isPresent()) {
                    result.put("success", true);
                    result.put("message", "获取当前用户信息成功");
                    result.put("user", userOptional.get());
                    
                    return ResponseEntity.ok(result);
                }
            }
            
            result.put("success", false);
            result.put("message", "获取当前用户信息失败");
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
        } catch (Exception e) {
            log.error("获取当前用户信息失败: {}", e.getMessage());
            
            result.put("success", false);
            result.put("message", "获取当前用户信息失败");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
    /**
     * 获取客户端IP地址
     * @param request 请求对象
     * @return 客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
