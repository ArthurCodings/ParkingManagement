package syx.admin.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 财务查询条件DTO
 * 用于查询充值记录和消费记录
 * 
 * @author syx
 */
@Data
public class FinancialQueryDTO {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 记录类型（用于消费记录）
     */
    private String consumptionType;
    
    /**
     * 开始时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}

