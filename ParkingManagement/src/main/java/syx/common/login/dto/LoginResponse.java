package syx.common.login.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 用户登录响应DTO
 * 
 * @author syx
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    
    /**
     * JWT令牌
     */
    private String token;
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 车牌号
     */
    private String licensePlate;
    
    /**
     * 账户余额
     */
    private BigDecimal balance;
    
    /**
     * 用户角色：admin-管理员、user-普通用户
     */
    private String role;
    
    /**
     * 账户状态：normal-正常、frozen-冻结
     */
    private String status;
}

