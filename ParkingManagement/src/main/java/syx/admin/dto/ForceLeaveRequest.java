package syx.admin.dto;

import lombok.Data;

/**
 * 强制离场请求DTO
 * 
 * @author syx
 */
@Data
public class ForceLeaveRequest {
    
    /**
     * 停车记录编号
     */
    private String recordNo;
    
    /**
     * 备注原因
     */
    private String remark;
}

