package syx.admin.dto;

import lombok.Data;

/**
 * 创建公告请求DTO
 * 
 * @author syx
 */
@Data
public class CreateAnnouncementRequest {
    
    /**
     * 公告标题
     */
    private String title;
    
    /**
     * 公告内容
     */
    private String content;
    
    /**
     * 公告类型：notice-通知、maintenance-维护、rule_change-规则变更
     */
    private String type;
}

