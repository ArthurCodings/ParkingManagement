package syx.admin.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import syx.admin.dto.AnnouncementManageDTO;
import syx.admin.dto.CreateAnnouncementRequest;
import syx.admin.dto.UpdateAnnouncementRequest;
import syx.admin.service.AdminAnnouncementService;
import syx.common.utils.Result;
import syx.common.utils.SecurityUtils;

import java.util.List;

/**
 * 管理员公告管理控制器
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/announcements")
@RequiredArgsConstructor
public class AdminAnnouncementController {
    
    private final AdminAnnouncementService announcementService;
    
    /**
     * 创建公告
     * 
     * @param request 创建请求
     * @return 公告ID
     */
    @PostMapping
    public Result<Long> createAnnouncement(@RequestBody CreateAnnouncementRequest request) {
        String createdBy = SecurityUtils.getCurrentUserId();
        log.info("管理员创建公告，标题: {}，创建者: {}", request.getTitle(), createdBy);
        Long id = announcementService.createAnnouncement(request, createdBy);
        return Result.success("创建公告成功", id);
    }
    
    /**
     * 查询公告列表
     * 
     * @param type 公告类型
     * @param status 公告状态
     * @return 公告列表
     */
    @GetMapping
    public Result<List<AnnouncementManageDTO>> getAnnouncementList(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        log.info("管理员查询公告列表，类型: {}，状态: {}", type, status);
        List<AnnouncementManageDTO> announcements = announcementService.getAnnouncementList(type, status);
        return Result.success(announcements);
    }
    
    /**
     * 查询公告详情
     * 
     * @param id 公告ID
     * @return 公告详情
     */
    @GetMapping("/{id}")
    public Result<AnnouncementManageDTO> getAnnouncementDetail(@PathVariable Long id) {
        log.info("管理员查询公告详情，ID: {}", id);
        AnnouncementManageDTO announcement = announcementService.getAnnouncementDetail(id);
        return Result.success(announcement);
    }
    
    /**
     * 更新公告
     * 
     * @param id 公告ID
     * @param request 更新请求
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<String> updateAnnouncement(@PathVariable Long id, @RequestBody UpdateAnnouncementRequest request) {
        log.info("管理员更新公告，ID: {}，请求: {}", id, request);
        announcementService.updateAnnouncement(id, request);
        return Result.success("更新公告成功");
    }
    
    /**
     * 删除公告
     * 
     * @param id 公告ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteAnnouncement(@PathVariable Long id) {
        log.info("管理员删除公告，ID: {}", id);
        announcementService.deleteAnnouncement(id);
        return Result.success("删除公告成功");
    }
}

