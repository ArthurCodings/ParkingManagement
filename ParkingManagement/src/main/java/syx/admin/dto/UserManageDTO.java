package syx.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户管理DTO
 * 用于管理员查看和管理用户信息
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserManageDTO {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 用户ID（9位数字）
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
     * 身份证号
     */
    private String idCard;
    
    /**
     * 性别
     */
    private String gender;
    
    /**
     * 年龄
     */
    private Integer age;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 车牌号
     */
    private String licensePlate;
    
    /**
     * 账户余额
     */
    private BigDecimal balance;
    
    /**
     * 角色
     */
    private String role;
    
    /**
     * 账户状态
     */
    private String status;
    
    /**
     * 状态中文名
     */
    private String statusName;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

