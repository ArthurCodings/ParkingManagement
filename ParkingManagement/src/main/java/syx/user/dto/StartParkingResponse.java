package syx.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 开始停车响应DTO
 * 
 * @author syx
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StartParkingResponse {
    
    /**
     * 停车记录编号
     */
    private String recordNo;
    
    /**
     * 车位编号
     */
    private String spaceNo;
    
    /**
     * 车位名称
     */
    private String spaceName;
    
    /**
     * 开始时间（时间戳）
     */
    private Long startTime;
    
    /**
     * 计划结束时间（时间戳）
     */
    private Long plannedEndTime;
    
    /**
     * 计划停车时长（小时）
     */
    private Integer plannedHours;
    
    /**
     * 计划费用
     */
    private BigDecimal plannedFee;
    
    /**
     * 剩余余额
     */
    private BigDecimal remainingBalance;
}

