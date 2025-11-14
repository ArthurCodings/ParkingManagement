package syx.user.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import syx.common.utils.Result;
import syx.user.entity.Announcement;
import syx.user.service.AnnouncementService;

import java.util.List;

/**
 * 公告控制器
 * 处理公告查看相关接口
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/user/announcements")
@RequiredArgsConstructor
public class AnnouncementController {
    
    private final AnnouncementService announcementService;
    
    /**
     * 查询已发布的公告列表
     * 
     * @return 公告列表
     */
    @GetMapping
    public Result<List<Announcement>> getAnnouncements() {
        log.info("查询公告列表");
        
        List<Announcement> announcements = announcementService.getPublishedAnnouncements();
        return Result.success(announcements);
    }
}

