package syx.admin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.user.entity.Announcement;

import java.util.List;
import java.util.Map;

/**
 * 管理员公告管理Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface AdminAnnouncementMapper {
    
    /**
     * 插入公告
     * 
     * @param announcement 公告信息
     * @return 影响行数
     */
    int insertAnnouncement(Announcement announcement);
    
    /**
     * 根据ID查询公告
     * 
     * @param id 公告ID
     * @return 公告信息
     */
    Announcement selectById(@Param("id") Long id);
    
    /**
     * 查询公告列表（包含创建者姓名）
     * 
     * @param type 公告类型（可选）
     * @param status 公告状态（可选）
     * @return 公告列表
     */
    List<Map<String, Object>> selectAnnouncementList(@Param("type") String type, 
                                                       @Param("status") String status);
    
    /**
     * 更新公告
     * 
     * @param announcement 公告信息
     * @return 影响行数
     */
    int updateAnnouncement(Announcement announcement);
    
    /**
     * 删除公告
     * 
     * @param id 公告ID
     * @return 影响行数
     */
    int deleteAnnouncement(@Param("id") Long id);
    
    /**
     * 统计公告数量
     * 
     * @param status 状态（可选）
     * @return 公告数量
     */
    int countAnnouncements(@Param("status") String status);
}

