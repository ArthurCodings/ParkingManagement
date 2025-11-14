package syx.admin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.admin.dto.UserQueryDTO;
import syx.common.login.entity.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 管理员用户管理Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface AdminUserMapper {
    
    /**
     * 查询所有用户（支持条件筛选）
     * 
     * @param queryDTO 查询条件
     * @return 用户列表
     */
    List<User> selectUserList(@Param("query") UserQueryDTO queryDTO);
    
    /**
     * 根据用户ID查询用户详情
     * 
     * @param userId 用户ID
     * @return 用户信息
     */
    User selectUserByUserId(@Param("userId") String userId);
    
    /**
     * 更新用户信息
     * 
     * @param user 用户信息
     * @return 影响行数
     */
    int updateUser(User user);
    
    /**
     * 更新用户密码
     * 
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 影响行数
     */
    int updateUserPassword(@Param("userId") String userId, @Param("newPassword") String newPassword);
    
    /**
     * 更新用户余额
     * 
     * @param userId 用户ID
     * @param balance 新余额
     * @return 影响行数
     */
    int updateUserBalance(@Param("userId") String userId, @Param("balance") BigDecimal balance);
    
    /**
     * 更新用户状态
     * 
     * @param userId 用户ID
     * @param status 状态
     * @return 影响行数
     */
    int updateUserStatus(@Param("userId") String userId, @Param("status") String status);
    
    /**
     * 统计用户数量
     * 
     * @param status 状态（可选）
     * @return 用户数量
     */
    int countUsers(@Param("status") String status);
    
    /**
     * 统计用户状态分布
     * 
     * @return 状态分布统计
     */
    List<Map<String, Object>> countUsersByStatus();
}

