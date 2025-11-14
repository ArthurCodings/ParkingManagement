package syx.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 充值请求DTO
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RechargeRequest {
    
    /**
     * 充值卡卡号
     */
    @NotBlank(message = "充值卡卡号不能为空")
    private String cardNo;
}

