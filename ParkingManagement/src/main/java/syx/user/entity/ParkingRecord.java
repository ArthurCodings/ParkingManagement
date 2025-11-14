package syx.user.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 停车记录实体类
 * 对应数据库表：parking_record
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingRecord {
    
    /**
     * 主键ID（自增）
     */
    private Long id;
    
    /**
     * 停车记录编号
     */
    private String recordNo;
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 车位编号
     */
    private String spaceNo;
    
    /**
     * 车牌号
     */
    private String licensePlate;
    
    /**
     * 开始停车时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束停车时间
     */
    private LocalDateTime endTime;
    
    /**
     * 计划停车时长（小时）
     */
    private Integer plannedHours;
    
    /**
     * 实际停车时长（小时）
     */
    private Integer actualHours;
    
    /**
     * 计划费用（元）
     */
    private BigDecimal plannedFee;
    
    /**
     * 实际费用（元）
     */
    private BigDecimal actualFee;
    
    /**
     * 超时费用（元）
     */
    private BigDecimal overtimeFee;
    
    /**
     * 停车状态：parking-停车中、completed-已完成、overtime-超时、forced_leave-强制离场
     */
    private String status;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

