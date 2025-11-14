package syx.user.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 续费停车请求DTO
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RenewParkingRequest {
    
    /**
     * 停车记录编号
     */
    private String recordNo;
    
    /**
     * 续费时长（小时）
     */
    @NotNull(message = "续费时长不能为空")
    @Min(value = 1, message = "续费时长至少为1小时")
    private Integer renewHours;
}

