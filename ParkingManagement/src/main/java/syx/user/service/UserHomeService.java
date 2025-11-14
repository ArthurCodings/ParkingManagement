package syx.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import syx.common.login.entity.User;
import syx.common.login.mapper.UserMapper;
import syx.user.dto.UserHomeDTO;
import syx.user.entity.ParkingRecord;
import syx.user.mapper.ParkingRecordMapper;
import syx.user.mapper.ParkingSpaceMapper;
import syx.user.entity.ParkingSpace;

import java.time.ZoneId;

/**
 * 用户首页服务类
 * 处理用户首页相关业务
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserHomeService {
    
    private final UserMapper userMapper;
    private final ParkingRecordMapper parkingRecordMapper;
    private final ParkingSpaceMapper parkingSpaceMapper;
    
    /**
     * 获取用户首页数据
     * 
     * @param userId 用户ID
     * @return 用户首页数据
     */
    public UserHomeDTO getUserHomeData(String userId) {
        log.info("获取用户首页数据，用户ID：{}", userId);
        
        // 1. 查询用户基本信息
        User user = userMapper.selectByUserId(userId);
        
        // 2. 查询当前是否有正在进行的停车
        ParkingRecord currentParking = parkingRecordMapper.selectCurrentParkingByUserId(userId);
        
        // 3. 构建首页数据
        UserHomeDTO.UserHomeDTOBuilder builder = UserHomeDTO.builder()
                .userId(user.getUserId())
                .realName(user.getRealName())
                .phone(user.getPhone())
                .licensePlate(user.getLicensePlate())
                .balance(user.getBalance())
                .isParking(currentParking != null);
        
        // 4. 如果正在停车，添加停车信息
        if (currentParking != null) {
            ParkingSpace space = parkingSpaceMapper.selectBySpaceNo(currentParking.getSpaceNo());
            
            // 计算计划结束时间
            long startTimeMillis = currentParking.getStartTime()
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
            long plannedEndTimeMillis = startTimeMillis + (currentParking.getPlannedHours() * 60 * 60 * 1000L);
            
            UserHomeDTO.CurrentParkingInfo parkingInfo = UserHomeDTO.CurrentParkingInfo.builder()
                    .spaceNo(currentParking.getSpaceNo())
                    .spaceName(space != null ? space.getSpaceName() : currentParking.getSpaceNo())
                    .recordNo(currentParking.getRecordNo())
                    .startTime(startTimeMillis)
                    .plannedEndTime(plannedEndTimeMillis)
                    .plannedHours(currentParking.getPlannedHours())
                    .plannedFee(currentParking.getPlannedFee())
                    .build();
            
            builder.currentParking(parkingInfo);
        }
        
        return builder.build();
    }
}

