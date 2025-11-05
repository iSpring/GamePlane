package com.gameplane.vo;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 密码重置VO类
 * 封装密码重置时的请求数据
 */
@Data
public class ResetPasswordVo {
    
    /**
     * 重置令牌
     */
    @NotBlank(message = "重置令牌不能为空")
    private String token;
    
    /**
     * 新密码
     */
    @NotBlank(message = "新密码不能为空")
    @Size(min = 8, max = 20, message = "新密码长度必须在8-20个字符之间")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]+$", 
             message = "新密码必须包含大小写字母、数字和特殊字符")
    private String password;
    
    /**
     * 确认新密码
     */
    @NotBlank(message = "确认新密码不能为空")
    private String confirmPassword;
}
