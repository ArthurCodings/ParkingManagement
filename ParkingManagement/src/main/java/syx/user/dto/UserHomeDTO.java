package syx.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 用户首页数据DTO
 * 包含用户基本信息和当前停车状态
 * 
 * @author syx
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserHomeDTO {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 车牌号
     */
    private String licensePlate;
    
    /**
     * 账户余额
     */
    private BigDecimal balance;
    
    /**
     * 是否正在停车
     */
    private Boolean isParking;
    
    /**
     * 当前停车信息（如果正在停车）
     */
    private CurrentParkingInfo currentParking;
    
    /**
     * 当前停车信息内部类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentParkingInfo {
        /**
         * 车位编号
         */
        private String spaceNo;
        
        /**
         * 车位名称
         */
        private String spaceName;
        
        /**
         * 停车记录编号
         */
        private String recordNo;
        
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
    }
}

