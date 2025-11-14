package syx.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.user.dto.ParkingSpaceQueryDTO;
import syx.user.entity.ParkingSpace;

import java.util.List;

/**
 * 车位Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface ParkingSpaceMapper {
    
    /**
     * 根据车位编号查询车位信息
     * 
     * @param spaceNo 车位编号
     * @return 车位信息
     */
    ParkingSpace selectBySpaceNo(@Param("spaceNo") String spaceNo);
    
    /**
     * 查询车位列表（支持筛选条件）
     * 
     * @param query 查询条件
     * @return 车位列表
     */
    List<ParkingSpace> selectList(@Param("query") ParkingSpaceQueryDTO query);
    
    /**
     * 查询所有空闲车位
     * 
     * @return 空闲车位列表
     */
    List<ParkingSpace> selectAvailableSpaces();
    
    /**
     * 更新车位状态
     * 
     * @param spaceNo 车位编号
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("spaceNo") String spaceNo, @Param("status") String status);
}

