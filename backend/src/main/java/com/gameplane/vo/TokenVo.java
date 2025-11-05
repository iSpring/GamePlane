package com.gameplane.vo;

import lombok.Data;

/**
 * JWT令牌VO类
 * 封装JWT令牌的响应数据
 */
@Data
public class TokenVo {
    
    /**
     * 访问令牌
     */
    private String accessToken;
    
    /**
     * 刷新令牌
     */
    private String refreshToken;
    
    /**
     * 令牌类型
     */
    private String tokenType = "Bearer";
    
    /**
     * 访问令牌过期时间（秒）
     */
    private Long expiresIn;
    
    /**
     * 刷新令牌过期时间（秒）
     */
    private Long refreshExpiresIn;
    
    /**
     * 构造函数
     */
    public TokenVo(String accessToken, String refreshToken, Long expiresIn, Long refreshExpiresIn) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
        this.refreshExpiresIn = refreshExpiresIn;
    }
}
