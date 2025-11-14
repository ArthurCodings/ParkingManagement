package syx.admin.dto;

import lombok.Data;

/**
 * 管理员重置用户密码请求DTO
 * 
 * @author syx
 */
@Data
public class ResetPasswordRequest {
    
    /**
     * 新密码
     */
    private String newPassword;
}

