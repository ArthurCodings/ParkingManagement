package syx.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 车位信息DTO
 * 用于返回车位列表数据
 * 
 * @author syx
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSpaceDTO {
    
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
     * 车位类型中文名称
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
     * 车位状态：available-空闲、occupied-占用、fault-故障、maintenance-维护中
     */
    private String status;
    
    /**
     * 车位状态中文名称
     */
    private String statusName;
    
    /**
     * 车位描述
     */
    private String description;
}

