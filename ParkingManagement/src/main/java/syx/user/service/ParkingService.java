package syx.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import syx.common.exception.BusinessException;
import syx.common.login.entity.User;
import syx.common.login.mapper.UserMapper;
import syx.user.dto.RenewParkingRequest;
import syx.user.dto.StartParkingRequest;
import syx.user.dto.StartParkingResponse;
import syx.user.entity.ConsumptionRecord;
import syx.user.entity.ParkingRecord;
import syx.user.entity.ParkingSpace;
import syx.user.mapper.ConsumptionRecordMapper;
import syx.user.mapper.ParkingRecordMapper;
import syx.user.mapper.ParkingSpaceMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * 停车服务类
 * 处理停车相关业务逻辑
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ParkingService {
    
    private final UserMapper userMapper;
    private final ParkingSpaceMapper parkingSpaceMapper;
    private final ParkingRecordMapper parkingRecordMapper;
    private final ConsumptionRecordMapper consumptionRecordMapper;
    
    /**
     * 开始停车
     * 
     * @param userId 用户ID
     * @param request 停车请求
     * @return 停车响应
     */
    @Transactional(rollbackFor = Exception.class)
    public StartParkingResponse startParking(String userId, StartParkingRequest request) {
        log.info("用户开始停车，用户ID：{}，车位编号：{}，计划时长：{}小时", 
                userId, request.getSpaceNo(), request.getPlannedHours());
        
        // 1. 查询用户信息
        User user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 2. 检查用户是否已有正在进行的停车
        ParkingRecord currentParking = parkingRecordMapper.selectCurrentParkingByUserId(userId);
        if (currentParking != null) {
            throw new BusinessException("您当前已有正在进行的停车，无法重复停车");
        }
        
        // 3. 查询车位信息
        ParkingSpace space = parkingSpaceMapper.selectBySpaceNo(request.getSpaceNo());
        if (space == null) {
            throw new BusinessException("车位不存在");
        }
        
        // 4. 检查车位状态
        if (!"available".equals(space.getStatus())) {
            throw new BusinessException("该车位当前不可用");
        }
        
        // 5. 计算停车费用
        BigDecimal plannedFee = space.getPricePerHour()
                .multiply(BigDecimal.valueOf(request.getPlannedHours()));
        
        // 6. 检查用户余额
        if (user.getBalance().compareTo(plannedFee) < 0) {
            throw new BusinessException("账户余额不足，请先充值");
        }
        
        // 7. 扣除费用
        BigDecimal newBalance = user.getBalance().subtract(plannedFee);
        userMapper.updateBalance(userId, newBalance);
        
        // 8. 创建停车记录
        LocalDateTime now = LocalDateTime.now();
        String recordNo = generateRecordNo();
        
        ParkingRecord record = new ParkingRecord();
        record.setRecordNo(recordNo);
        record.setUserId(userId);
        record.setSpaceNo(request.getSpaceNo());
        record.setLicensePlate(user.getLicensePlate());
        record.setStartTime(now);
        record.setPlannedHours(request.getPlannedHours());
        record.setPlannedFee(plannedFee);
        record.setOvertimeFee(BigDecimal.ZERO);
        record.setStatus("parking");
        record.setRemark("正常停车");
        
        parkingRecordMapper.insert(record);
        
        // 9. 更新车位状态为占用
        parkingSpaceMapper.updateStatus(request.getSpaceNo(), "occupied");
        
        // 10. 记录消费记录
        String consumptionRecordNo = generateConsumptionRecordNo();
        ConsumptionRecord consumption = new ConsumptionRecord();
        consumption.setRecordNo(consumptionRecordNo);
        consumption.setUserId(userId);
        consumption.setConsumptionType("parking");
        consumption.setAmount(plannedFee);
        consumption.setBalanceBefore(user.getBalance());
        consumption.setBalanceAfter(newBalance);
        consumption.setParkingRecordNo(recordNo);
        consumption.setDescription(space.getSpaceName() + "停车" + request.getPlannedHours() + "小时");
        consumption.setConsumptionTime(now);
        
        consumptionRecordMapper.insert(consumption);
        
        // 11. 构建响应
        long startTimeMillis = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        long plannedEndTimeMillis = startTimeMillis + (request.getPlannedHours() * 60 * 60 * 1000L);
        
        log.info("停车成功，记录编号：{}，扣除费用：{}元", recordNo, plannedFee);
        
        return StartParkingResponse.builder()
                .recordNo(recordNo)
                .spaceNo(request.getSpaceNo())
                .spaceName(space.getSpaceName())
                .startTime(startTimeMillis)
                .plannedEndTime(plannedEndTimeMillis)
                .plannedHours(request.getPlannedHours())
                .plannedFee(plannedFee)
                .remainingBalance(newBalance)
                .build();
    }
    
    /**
     * 续费停车
     * 
     * @param userId 用户ID
     * @param request 续费请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void renewParking(String userId, RenewParkingRequest request) {
        log.info("用户续费停车，用户ID：{}，续费时长：{}小时", userId, request.getRenewHours());
        
        // 1. 查询用户信息
        User user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 2. 查询当前停车记录
        ParkingRecord currentParking = parkingRecordMapper.selectCurrentParkingByUserId(userId);
        if (currentParking == null) {
            throw new BusinessException("您当前没有正在进行的停车");
        }
        
        // 3. 查询车位信息
        ParkingSpace space = parkingSpaceMapper.selectBySpaceNo(currentParking.getSpaceNo());
        if (space == null) {
            throw new BusinessException("车位信息不存在");
        }
        
        // 4. 计算续费金额
        BigDecimal renewFee = space.getPricePerHour()
                .multiply(BigDecimal.valueOf(request.getRenewHours()));
        
        // 5. 检查余额
        if (user.getBalance().compareTo(renewFee) < 0) {
            throw new BusinessException("账户余额不足，请先充值");
        }
        
        // 6. 扣除费用
        BigDecimal newBalance = user.getBalance().subtract(renewFee);
        userMapper.updateBalance(userId, newBalance);
        
        // 7. 更新停车记录
        int newPlannedHours = currentParking.getPlannedHours() + request.getRenewHours();
        BigDecimal newPlannedFee = currentParking.getPlannedFee().add(renewFee);
        
        currentParking.setPlannedHours(newPlannedHours);
        currentParking.setPlannedFee(newPlannedFee);
        currentParking.setRemark("已续费" + request.getRenewHours() + "小时");
        
        parkingRecordMapper.update(currentParking);
        
        // 8. 记录消费记录
        String consumptionRecordNo = generateConsumptionRecordNo();
        ConsumptionRecord consumption = new ConsumptionRecord();
        consumption.setRecordNo(consumptionRecordNo);
        consumption.setUserId(userId);
        consumption.setConsumptionType("renew");
        consumption.setAmount(renewFee);
        consumption.setBalanceBefore(user.getBalance());
        consumption.setBalanceAfter(newBalance);
        consumption.setParkingRecordNo(currentParking.getRecordNo());
        consumption.setDescription("续费" + request.getRenewHours() + "小时");
        consumption.setConsumptionTime(LocalDateTime.now());
        
        consumptionRecordMapper.insert(consumption);
        
        log.info("续费成功，记录编号：{}，续费金额：{}元", currentParking.getRecordNo(), renewFee);
    }
    
    /**
     * 离场
     * 
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void leaveParking(String userId) {
        log.info("用户申请离场，用户ID：{}", userId);
        
        // 1. 查询当前停车记录
        ParkingRecord currentParking = parkingRecordMapper.selectCurrentParkingByUserId(userId);
        if (currentParking == null) {
            throw new BusinessException("您当前没有正在进行的停车");
        }
        
        // 2. 计算实际停车时长（小时，向上取整）
        LocalDateTime now = LocalDateTime.now();
        long minutes = java.time.Duration.between(currentParking.getStartTime(), now).toMinutes();
        int actualHours = (int) Math.ceil(minutes / 60.0);
        
        // 3. 更新停车记录为已完成
        currentParking.setEndTime(now);
        currentParking.setActualHours(actualHours);
        currentParking.setActualFee(currentParking.getPlannedFee());
        currentParking.setStatus("completed");
        currentParking.setRemark("正常离场");
        
        parkingRecordMapper.endParking(currentParking);
        
        // 4. 更新车位状态为空闲
        parkingSpaceMapper.updateStatus(currentParking.getSpaceNo(), "available");
        
        log.info("离场成功，记录编号：{}，实际停车：{}小时", currentParking.getRecordNo(), actualHours);
    }
    
    /**
     * 查询用户当前停车记录
     * 
     * @param userId 用户ID
     * @return 停车记录
     */
    public ParkingRecord getCurrentParking(String userId) {
        return parkingRecordMapper.selectCurrentParkingByUserId(userId);
    }
    
    /**
     * 生成停车记录编号
     * 格式：PR + yyyyMMddHHmmss + 随机3位数字
     * 
     * @return 记录编号
     */
    private String generateRecordNo() {
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int) (Math.random() * 900) + 100;
        return "PR" + timeStr + random;
    }
    
    /**
     * 生成消费记录编号
     * 格式：CR + yyyyMMddHHmmss + 随机3位数字
     * 
     * @return 记录编号
     */
    private String generateConsumptionRecordNo() {
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int) (Math.random() * 900) + 100;
        return "CR" + timeStr + random;
    }
}

