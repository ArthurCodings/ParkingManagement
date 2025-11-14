package syx.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import syx.common.exception.BusinessException;
import syx.common.login.entity.User;
import syx.common.login.mapper.UserMapper;
import syx.user.dto.UpdatePasswordRequest;
import syx.user.dto.UpdateUserInfoRequest;
import syx.user.entity.ParkingRecord;
import syx.user.entity.RechargeRecord;
import syx.user.mapper.ParkingRecordMapper;
import syx.user.mapper.RechargeRecordMapper;

import java.util.List;

/**
 * 用户个人中心服务类
 * 处理用户信息修改、密码修改、历史记录查询等业务
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileService {
    
    private final UserMapper userMapper;
    private final ParkingRecordMapper parkingRecordMapper;
    private final RechargeRecordMapper rechargeRecordMapper;
    
    /**
     * 获取用户详细信息
     * 
     * @param userId 用户ID
     * @return 用户信息
     */
    public User getUserInfo(String userId) {
        log.info("获取用户详细信息，用户ID：{}", userId);
        return userMapper.selectByUserId(userId);
    }
    
    /**
     * 更新用户信息
     * 
     * @param userId 用户ID
     * @param request 更新请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(String userId, UpdateUserInfoRequest request) {
        log.info("更新用户信息，用户ID：{}", userId);
        
        // 1. 查询用户信息
        User user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 2. 如果修改了邮箱，检查邮箱唯一性
        if (StringUtils.hasText(request.getEmail()) && !request.getEmail().equals(user.getEmail())) {
            User emailUser = userMapper.selectByEmail(request.getEmail());
            if (emailUser != null && !emailUser.getUserId().equals(userId)) {
                throw new BusinessException("该邮箱已被其他用户使用");
            }
        }
        
        // 3. 更新用户信息
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setLicensePlate(request.getLicensePlate());
        
        int result = userMapper.updateById(user);
        if (result <= 0) {
            throw new BusinessException("更新用户信息失败");
        }
        
        log.info("用户信息更新成功，用户ID：{}", userId);
    }
    
    /**
     * 修改密码
     * 
     * @param userId 用户ID
     * @param request 修改密码请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(String userId, UpdatePasswordRequest request) {
        log.info("修改密码，用户ID：{}", userId);
        
        // 1. 验证两次新密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("两次输入的新密码不一致");
        }
        
        // 2. 查询用户信息
        User user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 3. 验证旧密码
        if (!user.getPassword().equals(request.getOldPassword())) {
            throw new BusinessException("旧密码不正确");
        }
        
        // 4. 更新密码
        int result = userMapper.updatePassword(userId, request.getNewPassword());
        if (result <= 0) {
            throw new BusinessException("修改密码失败");
        }
        
        log.info("密码修改成功，用户ID：{}", userId);
    }
    
    /**
     * 查询用户停车记录
     * 
     * @param userId 用户ID
     * @return 停车记录列表
     */
    public List<ParkingRecord> getParkingRecords(String userId) {
        log.info("查询用户停车记录，用户ID：{}", userId);
        return parkingRecordMapper.selectListByUserId(userId);
    }
    
    /**
     * 查询用户充值记录
     * 
     * @param userId 用户ID
     * @return 充值记录列表
     */
    public List<RechargeRecord> getRechargeRecords(String userId) {
        log.info("查询用户充值记录，用户ID：{}", userId);
        return rechargeRecordMapper.selectListByUserId(userId);
    }
}

