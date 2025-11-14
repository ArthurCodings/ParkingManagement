package syx.admin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.admin.dto.ParkingRecordQueryDTO;
import syx.user.entity.ParkingRecord;

import java.util.List;
import java.util.Map;

/**
 * 管理员停车记录管理Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface AdminParkingRecordMapper {
    
    /**
     * 查询停车记录列表（支持条件筛选）
     * 
     * @param queryDTO 查询条件
     * @return 停车记录列表
     */
    List<Map<String, Object>> selectParkingRecordList(@Param("query") ParkingRecordQueryDTO queryDTO);
    
    /**
     * 根据记录编号查询停车记录
     * 
     * @param recordNo 记录编号
     * @return 停车记录
     */
    ParkingRecord selectByRecordNo(@Param("recordNo") String recordNo);
    
    /**
     * 查询当前正在停车的记录列表
     * 
     * @return 停车记录列表
     */
    List<Map<String, Object>> selectCurrentParkingList();
    
    /**
     * 更新停车记录（用于强制离场等操作）
     * 
     * @param parkingRecord 停车记录
     * @return 影响行数
     */
    int updateParkingRecord(ParkingRecord parkingRecord);
    
    /**
     * 统计今日停车用户数
     * 
     * @return 用户数
     */
    int countTodayParkingUsers();
    
    /**
     * 统计当前占用车位数
     * 
     * @return 车位数
     */
    int countCurrentOccupiedSpaces();
    
    /**
     * 按日期统计停车记录
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计数据
     */
    List<Map<String, Object>> countParkingByDate(@Param("startDate") String startDate, 
                                                   @Param("endDate") String endDate);
}

