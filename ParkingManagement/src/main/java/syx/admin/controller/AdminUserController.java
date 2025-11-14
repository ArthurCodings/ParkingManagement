package syx.admin.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import syx.admin.dto.ResetPasswordRequest;
import syx.admin.dto.UpdateUserRequest;
import syx.admin.dto.UserManageDTO;
import syx.admin.dto.UserQueryDTO;
import syx.admin.service.AdminUserService;
import syx.common.utils.Result;

import java.util.List;

/**
 * 管理员用户管理控制器
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    
    private final AdminUserService adminUserService;
    
    /**
     * 查询用户列表
     * 
     * @param queryDTO 查询条件
     * @return 用户列表
     */
    @GetMapping
    public Result<List<UserManageDTO>> getUserList(UserQueryDTO queryDTO) {
        log.info("管理员查询用户列表，查询条件: {}", queryDTO);
        List<UserManageDTO> users = adminUserService.getUserList(queryDTO);
        return Result.success(users);
    }
    
    /**
     * 查询用户详情
     * 
     * @param userId 用户ID
     * @return 用户详情
     */
    @GetMapping("/{userId}")
    public Result<UserManageDTO> getUserDetail(@PathVariable String userId) {
        log.info("管理员查询用户详情，用户ID: {}", userId);
        UserManageDTO user = adminUserService.getUserDetail(userId);
        return Result.success(user);
    }
    
    /**
     * 更新用户信息
     * 
     * @param userId 用户ID
     * @param request 更新请求
     * @return 操作结果
     */
    @PutMapping("/{userId}")
    public Result<String> updateUser(@PathVariable String userId, @RequestBody UpdateUserRequest request) {
        log.info("管理员更新用户信息，用户ID: {}，请求: {}", userId, request);
        adminUserService.updateUser(userId, request);
        return Result.success("更新成功");
    }
    
    /**
     * 重置用户密码
     * 
     * @param userId 用户ID
     * @param request 重置请求
     * @return 操作结果
     */
    @PutMapping("/{userId}/password")
    public Result<String> resetPassword(@PathVariable String userId, @RequestBody ResetPasswordRequest request) {
        log.info("管理员重置用户密码，用户ID: {}", userId);
        adminUserService.resetUserPassword(userId, request.getNewPassword());
        return Result.success("密码重置成功");
    }
    
    /**
     * 冻结用户账户
     * 
     * @param userId 用户ID
     * @return 操作结果
     */
    @PutMapping("/{userId}/freeze")
    public Result<String> freezeUser(@PathVariable String userId) {
        log.info("管理员冻结用户账户，用户ID: {}", userId);
        adminUserService.freezeUser(userId);
        return Result.success("用户账户已冻结");
    }
    
    /**
     * 解冻用户账户
     * 
     * @param userId 用户ID
     * @return 操作结果
     */
    @PutMapping("/{userId}/unfreeze")
    public Result<String> unfreezeUser(@PathVariable String userId) {
        log.info("管理员解冻用户账户，用户ID: {}", userId);
        adminUserService.unfreezeUser(userId);
        return Result.success("用户账户已解冻");
    }
}

