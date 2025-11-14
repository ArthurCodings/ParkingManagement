package syx.user.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 开始停车请求DTO
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartParkingRequest {
    
    /**
     * 车位编号
     */
    @NotBlank(message = "车位编号不能为空")
    private String spaceNo;
    
    /**
     * 计划停车时长（小时）
     */
    @NotNull(message = "停车时长不能为空")
    @Min(value = 1, message = "停车时长至少为1小时")
    private Integer plannedHours;
}

