package syx.common.login.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.common.login.entity.User;

/**
 * 用户数据访问层接口
 * 
 * @author syx
 */
@Mapper
public interface UserMapper {
    
    /**
     * 根据手机号查询用户信息
     * 
     * @param phone 手机号
     * @return 用户信息，如果不存在则返回null
     */
    User selectByPhone(@Param("phone") String phone);
    
    /**
     * 根据用户ID查询用户信息
     * 
     * @param userId 用户ID
     * @return 用户信息，如果不存在则返回null
     */
    User selectByUserId(@Param("userId") String userId);
    
    /**
     * 根据邮箱查询用户信息（用于校验邮箱唯一性）
     * 
     * @param email 邮箱
     * @return 用户信息，如果不存在则返回null
     */
    User selectByEmail(@Param("email") String email);
    
    /**
     * 插入新用户
     * 
     * @param user 用户信息
     * @return 受影响的行数
     */
    int insert(User user);
    
    /**
     * 根据主键ID更新用户信息
     * 
     * @param user 用户信息
     * @return 受影响的行数
     */
    int updateById(User user);
    
    /**
     * 生成9位数字用户ID
     * 查询当前最大的用户ID，用于生成新的用户ID
     * 
     * @return 当前最大的用户ID
     */
    String selectMaxUserId();
    
    /**
     * 更新用户余额
     * 
     * @param userId 用户ID
     * @param balance 新余额
     * @return 受影响的行数
     */
    int updateBalance(@Param("userId") String userId, @Param("balance") java.math.BigDecimal balance);
    
    /**
     * 更新用户密码
     * 
     * @param userId 用户ID
     * @param password 新密码
     * @return 受影响的行数
     */
    int updatePassword(@Param("userId") String userId, @Param("password") String password);
}

