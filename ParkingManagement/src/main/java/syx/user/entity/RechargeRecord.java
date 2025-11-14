package syx.user.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录实体类
 * 对应数据库表：recharge_record
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RechargeRecord {
    
    /**
     * 主键ID（自增）
     */
    private Long id;
    
    /**
     * 充值记录编号
     */
    private String recordNo;
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 充值卡卡号
     */
    private String cardNo;
    
    /**
     * 充值金额（元）
     */
    private BigDecimal amount;
    
    /**
     * 充值前余额（元）
     */
    private BigDecimal balanceBefore;
    
    /**
     * 充值后余额（元）
     */
    private BigDecimal balanceAfter;
    
    /**
     * 充值时间
     */
    private LocalDateTime rechargeTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}

