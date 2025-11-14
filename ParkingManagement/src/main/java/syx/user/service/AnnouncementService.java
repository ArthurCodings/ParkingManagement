package syx.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import syx.user.entity.Announcement;
import syx.user.mapper.AnnouncementMapper;

import java.util.List;

/**
 * 公告服务类
 * 处理公告查看相关业务
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnnouncementService {
    
    private final AnnouncementMapper announcementMapper;
    
    /**
     * 查询已发布的公告列表
     * 
     * @return 公告列表
     */
    public List<Announcement> getPublishedAnnouncements() {
        log.info("查询已发布的公告列表");
        return announcementMapper.selectPublishedList();
    }
}

