package syx.admin.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建车位请求DTO
 * 
 * @author syx
 */
@Data
public class CreateParkingSpaceRequest {
    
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
     * 车位描述
     */
    private String description;
}

