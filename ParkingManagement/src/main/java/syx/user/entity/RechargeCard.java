package syx.user.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值卡实体类
 * 对应数据库表：recharge_card
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RechargeCard {
    
    /**
     * 主键ID（自增）
     */
    private Long id;
    
    /**
     * 充值卡卡号
     */
    private String cardNo;
    
    /**
     * 充值金额（元）
     */
    private BigDecimal amount;
    
    /**
     * 卡片状态：unused-未使用、used-已使用、expired-已过期
     */
    private String status;
    
    /**
     * 使用者用户ID
     */
    private String usedByUserId;
    
    /**
     * 使用时间
     */
    private LocalDateTime usedTime;
    
    /**
     * 创建者（管理员用户ID）
     */
    private String createdBy;
    
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

