package syx.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import syx.common.login.entity.User;
import syx.common.utils.Result;
import syx.common.utils.SecurityUtils;
import syx.user.dto.UpdatePasswordRequest;
import syx.user.dto.UpdateUserInfoRequest;
import syx.user.entity.ParkingRecord;
import syx.user.entity.RechargeRecord;
import syx.user.service.UserProfileService;

import java.util.List;

/**
 * 用户个人中心控制器
 * 处理用户信息修改、密码修改、历史记录查询等接口
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/user/profile")
@RequiredArgsConstructor
public class UserProfileController {
    
    private final UserProfileService userProfileService;
    
    /**
     * 获取用户详细信息
     * 
     * @return 用户信息
     */
    @GetMapping
    public Result<User> getUserInfo() {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("获取用户详细信息，用户ID：{}", userId);
        
        User user = userProfileService.getUserInfo(userId);
        return Result.success(user);
    }
    
    /**
     * 更新用户信息
     * 
     * @param request 更新请求
     * @return 响应结果
     */
    @PutMapping
    public Result<String> updateUserInfo(@Valid @RequestBody UpdateUserInfoRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("更新用户信息，用户ID：{}", userId);
        
        userProfileService.updateUserInfo(userId, request);
        return Result.success("用户信息更新成功", "更新成功");
    }
    
    /**
     * 修改密码
     * 
     * @param request 修改密码请求
     * @return 响应结果
     */
    @PutMapping("/password")
    public Result<String> updatePassword(@Valid @RequestBody UpdatePasswordRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("修改密码，用户ID：{}", userId);
        
        userProfileService.updatePassword(userId, request);
        return Result.success("密码修改成功", "修改成功");
    }
    
    /**
     * 查询停车记录
     * 
     * @return 停车记录列表
     */
    @GetMapping("/parking-records")
    public Result<List<ParkingRecord>> getParkingRecords() {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("查询停车记录，用户ID：{}", userId);
        
        List<ParkingRecord> records = userProfileService.getParkingRecords(userId);
        return Result.success(records);
    }
    
    /**
     * 查询充值记录
     * 
     * @return 充值记录列表
     */
    @GetMapping("/recharge-records")
    public Result<List<RechargeRecord>> getRechargeRecords() {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("查询充值记录，用户ID：{}", userId);
        
        List<RechargeRecord> records = userProfileService.getRechargeRecords(userId);
        return Result.success(records);
    }
}

