package syx.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import syx.admin.dto.DashboardStatisticsDTO;
import syx.admin.mapper.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 管理员仪表板服务类
 * 提供首页统计数据
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminDashboardService {
    
    private final AdminParkingRecordMapper parkingRecordMapper;
    private final AdminParkingSpaceMapper parkingSpaceMapper;
    private final AdminUserMapper adminUserMapper;
    private final AdminConsumptionRecordMapper consumptionRecordMapper;
    
    /**
     * 获取仪表板统计数据
     * 
     * @return 统计数据
     */
    public DashboardStatisticsDTO getDashboardStatistics() {
        // 今日停车用户数
        int todayParkingUsers = parkingRecordMapper.countTodayParkingUsers();
        
        // 当前占用车位数
        int currentOccupiedSpaces = parkingRecordMapper.countCurrentOccupiedSpaces();
        
        // 今日收入
        Map<String, Object> todayIncomeMap = consumptionRecordMapper.sumTodayIncome();
        BigDecimal todayIncome = (BigDecimal) todayIncomeMap.get("total_amount");
        if (todayIncome == null) {
            todayIncome = BigDecimal.ZERO;
        }
        
        // 车位统计
        int availableSpaces = parkingSpaceMapper.countSpacesByStatus("available");
        int occupiedSpaces = parkingSpaceMapper.countSpacesByStatus("occupied");
        int faultSpaces = parkingSpaceMapper.countSpacesByStatus("fault");
        int maintenanceSpaces = parkingSpaceMapper.countSpacesByStatus("maintenance");
        int totalSpaces = parkingSpaceMapper.countTotalSpaces();
        
        // 用户统计
        int totalUsers = adminUserMapper.countUsers(null);
        int normalUsers = adminUserMapper.countUsers("normal");
        int frozenUsers = adminUserMapper.countUsers("frozen");
        
        return DashboardStatisticsDTO.builder()
                .todayParkingUsers(todayParkingUsers)
                .currentOccupiedSpaces(currentOccupiedSpaces)
                .todayIncome(todayIncome)
                .availableSpaces(availableSpaces)
                .occupiedSpaces(occupiedSpaces)
                .faultSpaces(faultSpaces)
                .maintenanceSpaces(maintenanceSpaces)
                .totalSpaces(totalSpaces)
                .totalUsers(totalUsers)
                .normalUsers(normalUsers)
                .frozenUsers(frozenUsers)
                .build();
    }
}

