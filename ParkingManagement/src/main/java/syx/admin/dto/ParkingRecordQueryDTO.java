package syx.admin.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 停车记录查询条件DTO
 * 
 * @author syx
 */
@Data
public class ParkingRecordQueryDTO {
    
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
     * 停车状态
     */
    private String status;
    
    /**
     * 开始时间（查询范围起始）
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTimeBegin;
    
    /**
     * 开始时间（查询范围结束）
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTimeEnd;
}

