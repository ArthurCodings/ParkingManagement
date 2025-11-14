package syx.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 充值响应DTO
 * 
 * @author syx
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RechargeResponse {
    
    /**
     * 充值金额
     */
    private BigDecimal amount;
    
    /**
     * 充值前余额
     */
    private BigDecimal balanceBefore;
    
    /**
     * 充值后余额
     */
    private BigDecimal balanceAfter;
    
    /**
     * 充值时间（时间戳）
     */
    private Long rechargeTime;
}

