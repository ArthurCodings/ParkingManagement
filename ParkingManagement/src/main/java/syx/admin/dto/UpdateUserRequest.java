package syx.admin.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理员更新用户信息请求DTO
 * 
 * @author syx
 */
@Data
public class UpdateUserRequest {
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 车牌号
     */
    private String licensePlate;
    
    /**
     * 账户余额（管理员可手动调整）
     */
    private BigDecimal balance;
    
    /**
     * 账户状态
     */
    private String status;
}

