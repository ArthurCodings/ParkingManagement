package syx.admin.dto;

import lombok.Data;

/**
 * 充值卡查询条件DTO
 * 
 * @author syx
 */
@Data
public class RechargeCardQueryDTO {
    
    /**
     * 卡号（模糊查询）
     */
    private String cardNo;
    
    /**
     * 卡片状态
     */
    private String status;
    
    /**
     * 使用者用户ID
     */
    private String usedByUserId;
}

