package syx.admin.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建充值卡请求DTO
 * 
 * @author syx
 */
@Data
public class CreateRechargeCardRequest {
    
    /**
     * 充值金额（元）
     */
    private BigDecimal amount;
    
    /**
     * 过期时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;
}

