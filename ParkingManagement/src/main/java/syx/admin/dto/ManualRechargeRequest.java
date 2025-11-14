package syx.admin.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理员手动充值请求DTO
 * 用于特殊情况下管理员直接为用户充值
 * 
 * @author syx
 */
@Data
public class ManualRechargeRequest {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 充值金额（元）
     */
    private BigDecimal amount;
    
    /**
     * 备注说明
     */
    private String remark;
}

