package syx.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.user.entity.ParkingRecord;

import java.util.List;

/**
 * 停车记录Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface ParkingRecordMapper {
    
    /**
     * 插入停车记录
     * 
     * @param record 停车记录
     * @return 影响行数
     */
    int insert(ParkingRecord record);
    
    /**
     * 根据记录编号查询停车记录
     * 
     * @param recordNo 记录编号
     * @return 停车记录
     */
    ParkingRecord selectByRecordNo(@Param("recordNo") String recordNo);
    
    /**
     * 查询用户当前正在进行的停车记录
     * 
     * @param userId 用户ID
     * @return 停车记录
     */
    ParkingRecord selectCurrentParkingByUserId(@Param("userId") String userId);
    
    /**
     * 查询用户的停车记录列表
     * 
     * @param userId 用户ID
     * @return 停车记录列表
     */
    List<ParkingRecord> selectListByUserId(@Param("userId") String userId);
    
    /**
     * 更新停车记录
     * 
     * @param record 停车记录
     * @return 影响行数
     */
    int update(ParkingRecord record);
    
    /**
     * 结束停车
     * 
     * @param record 停车记录
     * @return 影响行数
     */
    int endParking(ParkingRecord record);
}

