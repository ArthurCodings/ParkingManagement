package syx.admin.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import syx.admin.dto.DashboardStatisticsDTO;
import syx.admin.service.AdminDashboardService;
import syx.common.utils.Result;

/**
 * 管理员仪表板控制器
 * 提供首页统计数据接口
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {
    
    private final AdminDashboardService dashboardService;
    
    /**
     * 获取仪表板统计数据
     * 
     * @return 统计数据
     */
    @GetMapping("/statistics")
    public Result<DashboardStatisticsDTO> getStatistics() {
        log.info("获取管理员仪表板统计数据");
        DashboardStatisticsDTO statistics = dashboardService.getDashboardStatistics();
        return Result.success(statistics);
    }
}

