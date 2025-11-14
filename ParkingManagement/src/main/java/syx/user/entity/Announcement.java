package syx.user.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 系统公告实体类
 * 对应数据库表：announcement
 * 
 * @author syx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Announcement {
    
    /**
     * 主键ID（自增）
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
     * 公告类型：notice-通知、maintenance-维护、rule_change-规则变更
     */
    private String type;
    
    /**
     * 公告状态：published-已发布、draft-草稿、archived-已归档
     */
    private String status;
    
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
    
    /**
     * 创建者（管理员用户ID）
     */
    private String createdBy;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

