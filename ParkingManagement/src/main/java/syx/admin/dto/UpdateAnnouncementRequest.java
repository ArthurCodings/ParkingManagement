package syx.admin.dto;

import lombok.Data;

/**
 * 更新公告请求DTO
 * 
 * @author syx
 */
@Data
public class UpdateAnnouncementRequest {
    
    /**
     * 公告标题
     */
    private String title;
    
    /**
     * 公告内容
     */
    private String content;
    
    /**
     * 公告类型
     */
    private String type;
    
    /**
     * 公告状态
     */
    private String status;
}

