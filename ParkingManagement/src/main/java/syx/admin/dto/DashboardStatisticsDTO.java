package syx.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 管理后台首页统计数据DTO
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatisticsDTO {
    
    /**
     * 今日停车用户数
     */
    private Integer todayParkingUsers;
    
    /**
     * 当前占用车位数
     */
    private Integer currentOccupiedSpaces;
    
    /**
     * 今日收入（元）
     */
    private BigDecimal todayIncome;
    
    /**
     * 空闲车位数
     */
    private Integer availableSpaces;
    
    /**
     * 占用车位数
     */
    private Integer occupiedSpaces;
    
    /**
     * 故障车位数
     */
    private Integer faultSpaces;
    
    /**
     * 维护中车位数
     */
    private Integer maintenanceSpaces;
    
    /**
     * 车位总数
     */
    private Integer totalSpaces;
    
    /**
     * 注册用户总数
     */
    private Integer totalUsers;
    
    /**
     * 正常用户数
     */
    private Integer normalUsers;
    
    /**
     * 冻结用户数
     */
    private Integer frozenUsers;
}

