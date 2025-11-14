package syx.common.login.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import syx.common.exception.BusinessException;
import syx.common.login.dto.LoginRequest;
import syx.common.login.dto.LoginResponse;
import syx.common.login.dto.RegisterRequest;
import syx.common.login.entity.User;
import syx.common.login.mapper.UserMapper;
import syx.common.utils.JwtUtil;
import syx.common.utils.ResultCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;

/**
 * 登录服务类
 * 处理用户登录和注册相关业务逻辑
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginService {
    
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    
    /**
     * 用户登录
     * 
     * @param request 登录请求
     * @return 登录响应（包含JWT令牌）
     */
    public LoginResponse login(LoginRequest request) {
        // 1. 根据手机号查询用户
        User user = userMapper.selectByPhone(request.getPhone());
        if (user == null) {
            log.warn("登录失败：用户不存在，手机号：{}", request.getPhone());
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        
        // 2. 验证密码（明文比较）
        if (!user.getPassword().equals(request.getPassword())) {
            log.warn("登录失败：密码错误，手机号：{}", request.getPhone());
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        
        // 3. 检查账户状态
        if ("frozen".equals(user.getStatus())) {
            log.warn("登录失败：账户已冻结，用户ID：{}", user.getUserId());
            throw new BusinessException(ResultCode.ACCOUNT_FROZEN);
        }
        
        // 4. 生成JWT令牌
        String token = jwtUtil.generateToken(user.getUserId(), user.getPhone(), user.getRole());
        
        // 5. 构建响应对象
        LoginResponse response = LoginResponse.builder()
                .token(token)
                .userId(user.getUserId())
                .realName(user.getRealName())
                .phone(user.getPhone())
                .licensePlate(user.getLicensePlate())
                .balance(user.getBalance())
                .role(user.getRole())
                .status(user.getStatus())
                .build();
        
        log.info("用户登录成功，用户ID：{}，手机号：{}", user.getUserId(), user.getPhone());
        return response;
    }
    
    /**
     * 用户注册
     * 
     * @param request 注册请求
     * @return 登录响应（注册成功后自动登录）
     */
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse register(RegisterRequest request) {
        // 1. 验证两次密码是否一致
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_NOT_MATCH);
        }
        
        // 2. 检查手机号是否已存在
        User existingUser = userMapper.selectByPhone(request.getPhone());
        if (existingUser != null) {
            log.warn("注册失败：手机号已存在，手机号：{}", request.getPhone());
            throw new BusinessException(ResultCode.PHONE_EXIST);
        }
        
        // 3. 如果填写了邮箱，检查邮箱是否已存在
        if (StringUtils.hasText(request.getEmail())) {
            User emailUser = userMapper.selectByEmail(request.getEmail());
            if (emailUser != null) {
                log.warn("注册失败：邮箱已存在，邮箱：{}", request.getEmail());
                throw new BusinessException(ResultCode.EMAIL_EXIST);
            }
        }
        
        // 4. 生成9位数字用户ID
        String userId = generateUserId();
        
        // 5. 根据身份证号计算年龄
        int age = calculateAgeFromIdCard(request.getIdCard());
        
        // 6. 构建用户对象
        User user = new User();
        user.setUserId(userId);
        user.setPhone(request.getPhone());
        user.setPassword(request.getPassword());  // 明文存储
        user.setRealName(request.getRealName());
        user.setIdCard(request.getIdCard());
        user.setGender(request.getGender());
        user.setAge(age);
        user.setEmail(request.getEmail());
        user.setLicensePlate(request.getLicensePlate());
        user.setBalance(BigDecimal.ZERO);  // 初始余额为0
        user.setRole("user");  // 默认为普通用户
        user.setStatus("normal");  // 默认状态为正常
        
        // 7. 插入数据库
        int result = userMapper.insert(user);
        if (result <= 0) {
            log.error("注册失败：数据库插入失败，手机号：{}", request.getPhone());
            throw new BusinessException("注册失败，请稍后重试");
        }
        
        // 8. 生成JWT令牌
        String token = jwtUtil.generateToken(userId, request.getPhone(), "user");
        
        // 9. 构建响应对象（注册成功后自动登录）
        LoginResponse response = LoginResponse.builder()
                .token(token)
                .userId(userId)
                .realName(request.getRealName())
                .phone(request.getPhone())
                .licensePlate(request.getLicensePlate())
                .balance(BigDecimal.ZERO)
                .role("user")
                .status("normal")
                .build();
        
        log.info("用户注册成功，用户ID：{}，手机号：{}", userId, request.getPhone());
        return response;
    }
    
    /**
     * 生成9位数字用户ID
     * 规则：从200000001开始递增
     * 
     * @return 用户ID
     */
    private String generateUserId() {
        String maxUserId = userMapper.selectMaxUserId();
        
        if (maxUserId == null) {
            // 如果没有普通用户，从200000001开始
            return "200000001";
        }
        
        // 将字符串转换为长整型，加1后再转回字符串
        long nextId = Long.parseLong(maxUserId) + 1;
        return String.valueOf(nextId);
    }
    
    /**
     * 根据身份证号计算年龄（周岁）
     * 
     * @param idCard 身份证号
     * @return 年龄
     */
    private int calculateAgeFromIdCard(String idCard) {
        try {
            // 从身份证号提取出生日期
            String birthStr = idCard.substring(6, 14);
            int year = Integer.parseInt(birthStr.substring(0, 4));
            int month = Integer.parseInt(birthStr.substring(4, 6));
            int day = Integer.parseInt(birthStr.substring(6, 8));
            
            // 计算年龄
            LocalDate birthDate = LocalDate.of(year, month, day);
            LocalDate now = LocalDate.now();
            return Period.between(birthDate, now).getYears();
        } catch (Exception e) {
            log.error("计算年龄失败，身份证号：{}", idCard, e);
            throw new BusinessException("身份证号格式不正确");
        }
    }
}

