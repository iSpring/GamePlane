package com.gameplane.util;

import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT工具类
 * 实现令牌的生成、验证和解析功能
 */
@Component
public class JwtUtil {
    
    /**
     * JWT密钥
     */
    @Value("${jwt.secret}")
    private String secret;
    
    /**
     * 访问令牌过期时间（毫秒）
     */
    @Value("${jwt.expiration}")
    private Long expiration;
    
    /**
     * 刷新令牌过期时间（毫秒）
     */
    @Value("${jwt.refresh-expiration}")
    private Long refreshExpiration;
    
    /**
     * 从令牌中获取用户名
     * @param token JWT令牌
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }
    
    /**
     * 从令牌中获取过期时间
     * @param token JWT令牌
     * @return 过期时间
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }
    
    /**
     * 从令牌中获取声明
     * @param token JWT令牌
     * @param claimsResolver 声明解析器
     * @param <T> 返回类型
     * @return 声明值
     */
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * 从令牌中获取所有声明
     * @param token JWT令牌
     * @return 声明集合
     */
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secret.getBytes())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    /**
     * 检查令牌是否过期
     * @param token JWT令牌
     * @return 是否过期
     */
    private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }
    
    /**
     * 生成访问令牌
     * @param userDetails 用户详情
     * @return 访问令牌
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return doGenerateToken(claims, userDetails.getUsername(), expiration);
    }
    
    /**
     * 生成刷新令牌
     * @param userDetails 用户详情
     * @return 刷新令牌
     */
    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return doGenerateToken(claims, userDetails.getUsername(), refreshExpiration);
    }
    
    /**
     * 生成重置密码令牌
     * @param username 用户名
     * @return 重置密码令牌
     */
    public String generateResetPasswordToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "reset_password");
        // 重置密码令牌有效期为1小时
        return doGenerateToken(claims, username, 3600000L);
    }
    
    /**
     * 生成令牌
     * @param claims 声明
     * @param subject 主题（用户名）
     * @param expirationTime 过期时间
     * @return 令牌
     */
    private String doGenerateToken(Map<String, Object> claims, String subject, Long expirationTime) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(SignatureAlgorithm.HS512, secret.getBytes())
                .compact();
    }
    
    /**
     * 验证令牌
     * @param token JWT令牌
     * @param userDetails 用户详情
     * @return 是否有效
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = getUsernameFromToken(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
    
    /**
     * 验证重置密码令牌
     * @param token 重置密码令牌
     * @return 是否有效
     */
    public Boolean validateResetPasswordToken(String token) {
        try {
            final Claims claims = getAllClaimsFromToken(token);
            String type = (String) claims.get("type");
            return "reset_password".equals(type) && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 从重置密码令牌中获取用户名
     * @param token 重置密码令牌
     * @return 用户名
     */
    public String getUsernameFromResetToken(String token) {
        if (!validateResetPasswordToken(token)) {
            return null;
        }
        return getUsernameFromToken(token);
    }
    
    /**
     * 刷新访问令牌
     * @param refreshToken 刷新令牌
     * @param userDetails 用户详情
     * @return 新的访问令牌
     */
    public String refreshAccessToken(String refreshToken, UserDetails userDetails) {
        if (!validateToken(refreshToken, userDetails)) {
            return null;
        }
        return generateToken(userDetails);
    }
}
