package syx.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 车位管理DTO
 * 用于管理员查看和管理车位信息
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSpaceManageDTO {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 车位编号
     */
    private String spaceNo;
    
    /**
     * 车位名称
     */
    private String spaceName;
    
    /**
     * 车位类型
     */
    private String spaceType;
    
    /**
     * 车位类型中文名
     */
    private String spaceTypeName;
    
    /**
     * 所属区域
     */
    private String area;
    
    /**
     * 每小时价格（元）
     */
    private BigDecimal pricePerHour;
    
    /**
     * 车位状态
     */
    private String status;
    
    /**
     * 状态中文名
     */
    private String statusName;
    
    /**
     * 车位描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

