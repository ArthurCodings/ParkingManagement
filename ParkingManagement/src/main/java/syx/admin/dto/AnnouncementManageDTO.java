package syx.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 公告管理DTO
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnnouncementManageDTO {
    
    /**
     * 主键ID
     */
    private Long id;
    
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
     * 公告类型中文名
     */
    private String typeName;
    
    /**
     * 公告状态
     */
    private String status;
    
    /**
     * 状态中文名
     */
    private String statusName;
    
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
    
    /**
     * 创建者（管理员用户ID）
     */
    private String createdBy;
    
    /**
     * 创建者姓名
     */
    private String createdByName;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

