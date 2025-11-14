package syx.user.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 消费记录实体类
 * 对应数据库表：consumption_record
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsumptionRecord {
    
    /**
     * 主键ID（自增）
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
     * 消费类型：parking-停车、renew-续费、overtime-超时
     */
    private String consumptionType;
    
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

