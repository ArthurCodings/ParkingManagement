package syx.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import syx.admin.dto.AnnouncementManageDTO;
import syx.admin.dto.CreateAnnouncementRequest;
import syx.admin.dto.UpdateAnnouncementRequest;
import syx.admin.mapper.AdminAnnouncementMapper;
import syx.common.exception.BusinessException;
import syx.user.entity.Announcement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员公告管理服务类
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAnnouncementService {
    
    private final AdminAnnouncementMapper announcementMapper;
    
    /**
     * 创建公告
     * 
     * @param request 创建请求
     * @param createdBy 创建者用户ID
     * @return 公告ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createAnnouncement(CreateAnnouncementRequest request, String createdBy) {
        Announcement announcement = new Announcement();
        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setType(request.getType());
        announcement.setStatus("published");
        announcement.setPublishTime(LocalDateTime.now());
        announcement.setCreatedBy(createdBy);
        
        int result = announcementMapper.insertAnnouncement(announcement);
        if (result == 0) {
            throw new BusinessException("创建公告失败");
        }
        
        log.info("管理员创建公告成功，标题: {}，创建者: {}", request.getTitle(), createdBy);
        return announcement.getId();
    }
    
    /**
     * 查询公告列表
     * 
     * @param type 公告类型
     * @param status 公告状态
     * @return 公告列表
     */
    public List<AnnouncementManageDTO> getAnnouncementList(String type, String status) {
        List<Map<String, Object>> announcements = announcementMapper.selectAnnouncementList(type, status);
        return announcements.stream().map(this::convertToManageDTO).collect(Collectors.toList());
    }
    
    /**
     * 查询公告详情
     * 
     * @param id 公告ID
     * @return 公告详情
     */
    public AnnouncementManageDTO getAnnouncementDetail(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }
        
        // 需要查询创建者姓名
        List<Map<String, Object>> announcements = announcementMapper.selectAnnouncementList(null, null);
        Map<String, Object> announcementMap = announcements.stream()
                .filter(a -> id.equals(((Number) a.get("id")).longValue()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("公告不存在"));
        
        return convertToManageDTO(announcementMap);
    }
    
    /**
     * 更新公告
     * 
     * @param id 公告ID
     * @param request 更新请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAnnouncement(Long id, UpdateAnnouncementRequest request) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }
        
        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setType(request.getType());
        announcement.setStatus(request.getStatus());
        
        int result = announcementMapper.updateAnnouncement(announcement);
        if (result == 0) {
            throw new BusinessException("更新公告失败");
        }
        
        log.info("管理员更新公告，ID: {}", id);
    }
    
    /**
     * 删除公告
     * 
     * @param id 公告ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteAnnouncement(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }
        
        int result = announcementMapper.deleteAnnouncement(id);
        if (result == 0) {
            throw new BusinessException("删除公告失败");
        }
        
        log.info("管理员删除公告，ID: {}", id);
    }
    
    /**
     * 转换为管理DTO
     * 
     * @param announcementMap 公告Map
     * @return 管理DTO
     */
    private AnnouncementManageDTO convertToManageDTO(Map<String, Object> announcementMap) {
        return AnnouncementManageDTO.builder()
                .id(((Number) announcementMap.get("id")).longValue())
                .title((String) announcementMap.get("title"))
                .content((String) announcementMap.get("content"))
                .type((String) announcementMap.get("type"))
                .typeName(getTypeName((String) announcementMap.get("type")))
                .status((String) announcementMap.get("status"))
                .statusName(getStatusName((String) announcementMap.get("status")))
                .publishTime((LocalDateTime) announcementMap.get("publish_time"))
                .createdBy((String) announcementMap.get("created_by"))
                .createdByName((String) announcementMap.get("created_by_name"))
                .createTime((LocalDateTime) announcementMap.get("create_time"))
                .updateTime((LocalDateTime) announcementMap.get("update_time"))
                .build();
    }
    
    /**
     * 获取公告类型中文名
     * 
     * @param type 公告类型
     * @return 公告类型中文名
     */
    private String getTypeName(String type) {
        switch (type) {
            case "notice":
                return "通知";
            case "maintenance":
                return "维护";
            case "rule_change":
                return "规则变更";
            default:
                return "未知";
        }
    }
    
    /**
     * 获取状态中文名
     * 
     * @param status 状态
     * @return 状态中文名
     */
    private String getStatusName(String status) {
        switch (status) {
            case "published":
                return "已发布";
            case "draft":
                return "草稿";
            case "archived":
                return "已归档";
            default:
                return "未知";
        }
    }
}

