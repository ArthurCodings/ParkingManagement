package syx.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import syx.admin.dto.UpdateUserRequest;
import syx.admin.dto.UserManageDTO;
import syx.admin.dto.UserQueryDTO;
import syx.admin.mapper.AdminUserMapper;
import syx.common.exception.BusinessException;
import syx.common.login.entity.User;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理员用户管理服务类
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserService {
    
    private final AdminUserMapper adminUserMapper;
    
    /**
     * 查询用户列表
     * 
     * @param queryDTO 查询条件
     * @return 用户列表
     */
    public List<UserManageDTO> getUserList(UserQueryDTO queryDTO) {
        List<User> users = adminUserMapper.selectUserList(queryDTO);
        return users.stream().map(this::convertToManageDTO).collect(Collectors.toList());
    }
    
    /**
     * 根据用户ID查询用户详情
     * 
     * @param userId 用户ID
     * @return 用户详情
     */
    public UserManageDTO getUserDetail(String userId) {
        User user = adminUserMapper.selectUserByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToManageDTO(user);
    }
    
    /**
     * 更新用户信息
     * 
     * @param userId 用户ID
     * @param request 更新请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(String userId, UpdateUserRequest request) {
        User user = adminUserMapper.selectUserByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 更新用户信息
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setLicensePlate(request.getLicensePlate());
        
        if (request.getBalance() != null) {
            user.setBalance(request.getBalance());
        }
        
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        
        int result = adminUserMapper.updateUser(user);
        if (result == 0) {
            throw new BusinessException("更新用户信息失败");
        }
        
        log.info("管理员更新用户信息成功，用户ID: {}", userId);
    }
    
    /**
     * 重置用户密码
     * 
     * @param userId 用户ID
     * @param newPassword 新密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetUserPassword(String userId, String newPassword) {
        User user = adminUserMapper.selectUserByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        int result = adminUserMapper.updateUserPassword(userId, newPassword);
        if (result == 0) {
            throw new BusinessException("重置密码失败");
        }
        
        log.info("管理员重置用户密码成功，用户ID: {}", userId);
    }
    
    /**
     * 冻结用户账户
     * 
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void freezeUser(String userId) {
        updateUserStatus(userId, "frozen");
        log.info("管理员冻结用户账户，用户ID: {}", userId);
    }
    
    /**
     * 解冻用户账户
     * 
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void unfreezeUser(String userId) {
        updateUserStatus(userId, "normal");
        log.info("管理员解冻用户账户，用户ID: {}", userId);
    }
    
    /**
     * 更新用户状态
     * 
     * @param userId 用户ID
     * @param status 状态
     */
    private void updateUserStatus(String userId, String status) {
        User user = adminUserMapper.selectUserByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        int result = adminUserMapper.updateUserStatus(userId, status);
        if (result == 0) {
            throw new BusinessException("更新用户状态失败");
        }
    }
    
    /**
     * 手动调整用户余额
     * 
     * @param userId 用户ID
     * @param amount 调整金额（正数为增加，负数为减少）
     */
    @Transactional(rollbackFor = Exception.class)
    public void adjustUserBalance(String userId, java.math.BigDecimal amount) {
        User user = adminUserMapper.selectUserByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        java.math.BigDecimal newBalance = user.getBalance().add(amount);
        if (newBalance.compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new BusinessException("余额不足，无法减少");
        }
        
        int result = adminUserMapper.updateUserBalance(userId, newBalance);
        if (result == 0) {
            throw new BusinessException("调整余额失败");
        }
        
        log.info("管理员手动调整用户余额，用户ID: {}，调整金额: {}，新余额: {}", userId, amount, newBalance);
    }
    
    /**
     * 转换为管理DTO
     * 
     * @param user 用户实体
     * @return 管理DTO
     */
    private UserManageDTO convertToManageDTO(User user) {
        return UserManageDTO.builder()
                .id(user.getId())
                .userId(user.getUserId())
                .phone(user.getPhone())
                .realName(user.getRealName())
                .idCard(user.getIdCard())
                .gender(user.getGender())
                .age(user.getAge())
                .email(user.getEmail())
                .licensePlate(user.getLicensePlate())
                .balance(user.getBalance())
                .role(user.getRole())
                .status(user.getStatus())
                .statusName(getStatusName(user.getStatus()))
                .createTime(user.getCreateTime())
                .updateTime(user.getUpdateTime())
                .build();
    }
    
    /**
     * 获取状态中文名
     * 
     * @param status 状态
     * @return 状态中文名
     */
    private String getStatusName(String status) {
        switch (status) {
            case "normal":
                return "正常";
            case "frozen":
                return "冻结";
            default:
                return "未知";
        }
    }
}

