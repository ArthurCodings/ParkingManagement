package syx.common.login.dto;

import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 用户注册请求DTO
 * 
 * @author syx
 */
@Data
public class RegisterRequest {
    
    /**
     * 手机号（必填，用于登录）
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    /**
     * 密码（必填，明文存储）
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    
    /**
     * 确认密码（必填）
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
    
    /**
     * 真实姓名（必填）
     */
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    
    /**
     * 身份证号（必填，用于计算年龄）
     */
    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$", 
             message = "身份证号格式不正确")
    private String idCard;
    
    /**
     * 性别（必填：男、女）
     */
    @NotBlank(message = "性别不能为空")
    @Pattern(regexp = "^(男|女)$", message = "性别只能是男或女")
    private String gender;
    
    /**
     * 邮箱（可选，如填写需验证格式和唯一性）
     */
    @Email(message = "邮箱格式不正确")
    private String email;
    
    /**
     * 车牌号（必填）
     */
    @NotBlank(message = "车牌号不能为空")
    @Pattern(regexp = "^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-Z][A-Z0-9]{5,6}$", 
             message = "车牌号格式不正确")
    private String licensePlate;
}

