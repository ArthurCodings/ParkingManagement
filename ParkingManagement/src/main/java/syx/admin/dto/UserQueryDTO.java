package syx.admin.dto;

import lombok.Data;

/**
 * 用户查询条件DTO
 * 用于管理员搜索用户
 * 
 * @author syx
 */
@Data
public class UserQueryDTO {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 车牌号
     */
    private String licensePlate;
    
    /**
     * 账户状态
     */
    private String status;
}

