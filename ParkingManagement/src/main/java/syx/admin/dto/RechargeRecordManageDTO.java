package syx.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录管理DTO
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RechargeRecordManageDTO {
    
    /**
     * 主键ID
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
     * 用户姓名
     */
    private String userName;
    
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

