package syx.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新用户信息请求DTO
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserInfoRequest {
    
    /**
     * 真实姓名
     */
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    
    /**
     * 邮箱（可选）
     */
    @Email(message = "邮箱格式不正确")
    private String email;
    
    /**
     * 车牌号
     */
    @NotBlank(message = "车牌号不能为空")
    private String licensePlate;
}

