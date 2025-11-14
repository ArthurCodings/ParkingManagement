package syx.admin.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 更新车位信息请求DTO
 * 
 * @author syx
 */
@Data
public class UpdateParkingSpaceRequest {
    
    /**
     * 车位名称
     */
    private String spaceName;
    
    /**
     * 车位类型
     */
    private String spaceType;
    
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
     * 车位描述
     */
    private String description;
}

