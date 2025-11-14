package syx.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 消费记录管理DTO
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsumptionRecordManageDTO {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 消费记录编号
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
     * 消费类型
     */
    private String consumptionType;
    
    /**
     * 消费类型中文名
     */
    private String consumptionTypeName;
    
    /**
     * 消费金额（元）
     */
    private BigDecimal amount;
    
    /**
     * 消费前余额（元）
     */
    private BigDecimal balanceBefore;
    
    /**
     * 消费后余额（元）
     */
    private BigDecimal balanceAfter;
    
    /**
     * 关联的停车记录编号
     */
    private String parkingRecordNo;
    
    /**
     * 消费描述
     */
    private String description;
    
    /**
     * 消费时间
     */
    private LocalDateTime consumptionTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}

