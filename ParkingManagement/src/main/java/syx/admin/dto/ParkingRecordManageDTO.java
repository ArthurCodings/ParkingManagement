package syx.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 停车记录管理DTO
 * 用于管理员查看停车记录详情
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingRecordManageDTO {
    
    /**
     * 主键ID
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
     * 用户姓名
     */
    private String userName;
    
    /**
     * 车位编号
     */
    private String spaceNo;
    
    /**
     * 车位名称
     */
    private String spaceName;
    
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
     * 停车状态
     */
    private String status;
    
    /**
     * 状态中文名
     */
    private String statusName;
    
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

