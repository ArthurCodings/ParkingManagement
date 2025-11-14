package syx.admin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.user.entity.ParkingSpace;

import java.util.List;
import java.util.Map;

/**
 * 管理员车位管理Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface AdminParkingSpaceMapper {
    
    /**
     * 插入车位
     * 
     * @param parkingSpace 车位信息
     * @return 影响行数
     */
    int insertParkingSpace(ParkingSpace parkingSpace);
    
    /**
     * 根据车位编号查询车位
     * 
     * @param spaceNo 车位编号
     * @return 车位信息
     */
    ParkingSpace selectBySpaceNo(@Param("spaceNo") String spaceNo);
    
    /**
     * 查询所有车位列表
     * 
     * @param area 区域（可选）
     * @param status 状态（可选）
     * @param spaceType 车位类型（可选）
     * @return 车位列表
     */
    List<ParkingSpace> selectParkingSpaceList(@Param("area") String area, 
                                               @Param("status") String status, 
                                               @Param("spaceType") String spaceType);
    
    /**
     * 更新车位信息
     * 
     * @param parkingSpace 车位信息
     * @return 影响行数
     */
    int updateParkingSpace(ParkingSpace parkingSpace);
    
    /**
     * 更新车位状态
     * 
     * @param spaceNo 车位编号
     * @param status 状态
     * @return 影响行数
     */
    int updateParkingSpaceStatus(@Param("spaceNo") String spaceNo, @Param("status") String status);
    
    /**
     * 删除车位
     * 
     * @param spaceNo 车位编号
     * @return 影响行数
     */
    int deleteParkingSpace(@Param("spaceNo") String spaceNo);
    
    /**
     * 统计车位状态分布
     * 
     * @return 状态分布统计
     */
    List<Map<String, Object>> countParkingSpacesByStatus();
    
    /**
     * 统计车位总数
     * 
     * @return 车位总数
     */
    int countTotalSpaces();
    
    /**
     * 根据状态统计车位数量
     * 
     * @param status 状态
     * @return 车位数量
     */
    int countSpacesByStatus(@Param("status") String status);
}

