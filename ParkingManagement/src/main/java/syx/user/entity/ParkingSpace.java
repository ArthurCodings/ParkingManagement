package syx.user.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 车位实体类
 * 对应数据库表：parking_space
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSpace {
    
    /**
     * 主键ID（自增）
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
     * 车位类型：standard-标准车位、large-大型车位、disabled-残疾人车位、vip-VIP车位
     */
    private String spaceType;
    
    /**
     * 所属区域：A区、B区、地下车库、VIP区
     */
    private String area;
    
    /**
     * 每小时价格（元）
     */
    private BigDecimal pricePerHour;
    
    /**
     * 车位状态：available-空闲、occupied-占用、fault-故障、maintenance-维护中
     */
    private String status;
    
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

