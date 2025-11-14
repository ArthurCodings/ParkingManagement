package syx.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值卡管理DTO
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RechargeCardManageDTO {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 充值卡卡号
     */
    private String cardNo;
    
    /**
     * 充值金额（元）
     */
    private BigDecimal amount;
    
    /**
     * 卡片状态
     */
    private String status;
    
    /**
     * 状态中文名
     */
    private String statusName;
    
    /**
     * 使用者用户ID
     */
    private String usedByUserId;
    
    /**
     * 使用者姓名
     */
    private String usedByUserName;
    
    /**
     * 使用时间
     */
    private LocalDateTime usedTime;
    
    /**
     * 创建者（管理员用户ID）
     */
    private String createdBy;
    
    /**
     * 创建者姓名
     */
    private String createdByName;
    
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

