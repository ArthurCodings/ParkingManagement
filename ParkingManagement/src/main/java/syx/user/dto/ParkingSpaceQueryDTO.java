package syx.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 车位查询条件DTO
 * 用于车位列表筛选
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSpaceQueryDTO {
    
    /**
     * 所属区域（可选）
     */
    private String area;
    
    /**
     * 车位状态（可选）
     */
    private String status;
    
    /**
     * 车位类型（可选）
     */
    private String spaceType;
    
    /**
     * 最低价格（可选）
     */
    private BigDecimal minPrice;
    
    /**
     * 最高价格（可选）
     */
    private BigDecimal maxPrice;
}

