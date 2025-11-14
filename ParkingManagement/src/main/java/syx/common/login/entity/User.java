package syx.common.login.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：user
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    /**
     * 主键ID（自增）
     */
    private Long id;
    
    /**
     * 用户ID（9位数字）
     */
    private String userId;
    
    /**
     * 手机号（用于登录）
     */
    private String phone;
    
    /**
     * 密码（明文存储）
     */
    private String password;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 身份证号
     */
    private String idCard;
    
    /**
     * 性别：男、女
     */
    private String gender;
    
    /**
     * 年龄（根据身份证号计算）
     */
    private Integer age;
    
    /**
     * 邮箱（可选）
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
     * 角色：admin-管理员、user-普通用户
     */
    private String role;
    
    /**
     * 账户状态：normal-正常、frozen-冻结
     */
    private String status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

