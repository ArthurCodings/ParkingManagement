package syx.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import syx.common.utils.Result;
import syx.common.utils.SecurityUtils;
import syx.user.dto.RenewParkingRequest;
import syx.user.dto.StartParkingRequest;
import syx.user.dto.StartParkingResponse;
import syx.user.entity.ParkingRecord;
import syx.user.service.ParkingService;

/**
 * 停车管理控制器
 * 处理停车、续费、离场等接口
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/user/parking")
@RequiredArgsConstructor
public class ParkingController {
    
    private final ParkingService parkingService;
    
    /**
     * 开始停车
     * 
     * @param request 停车请求
     * @return 停车响应
     */
    @PostMapping("/start")
    public Result<StartParkingResponse> startParking(@Valid @RequestBody StartParkingRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("用户开始停车，用户ID：{}，车位编号：{}", userId, request.getSpaceNo());
        
        StartParkingResponse response = parkingService.startParking(userId, request);
        return Result.success("停车成功", response);
    }
    
    /**
     * 续费停车
     * 
     * @param request 续费请求
     * @return 响应结果
     */
    @PostMapping("/renew")
    public Result<String> renewParking(@Valid @RequestBody RenewParkingRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("用户续费停车，用户ID：{}，续费时长：{}小时", userId, request.getRenewHours());
        
        parkingService.renewParking(userId, request);
        return Result.success("续费成功", "续费成功");
    }
    
    /**
     * 离场
     * 
     * @return 响应结果
     */
    @PostMapping("/leave")
    public Result<String> leaveParking() {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("用户申请离场，用户ID：{}", userId);
        
        parkingService.leaveParking(userId);
        return Result.success("离场成功", "离场成功");
    }
    
    /**
     * 查询当前停车状态
     * 
     * @return 当前停车记录
     */
    @GetMapping("/current")
    public Result<ParkingRecord> getCurrentParking() {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("查询当前停车状态，用户ID：{}", userId);
        
        ParkingRecord parking = parkingService.getCurrentParking(userId);
        return Result.success(parking);
    }
}

