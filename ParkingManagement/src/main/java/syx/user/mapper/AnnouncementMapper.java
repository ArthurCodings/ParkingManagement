package syx.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import syx.user.entity.Announcement;

import java.util.List;

/**
 * 公告Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface AnnouncementMapper {
    
    /**
     * 查询已发布的公告列表（按发布时间降序）
     * 
     * @return 公告列表
     */
    List<Announcement> selectPublishedList();
}

