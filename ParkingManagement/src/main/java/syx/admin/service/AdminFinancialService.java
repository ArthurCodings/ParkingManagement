package syx.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import syx.admin.dto.*;
import syx.admin.mapper.*;
import syx.common.exception.BusinessException;
import syx.common.login.entity.User;
import syx.user.entity.RechargeCard;
import syx.user.entity.RechargeRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员财务管理服务类
 * 包括充值卡管理、充值记录、消费记录等
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminFinancialService {
    
    private final AdminRechargeCardMapper rechargeCardMapper;
    private final AdminRechargeRecordMapper rechargeRecordMapper;
    private final AdminConsumptionRecordMapper consumptionRecordMapper;
    private final AdminUserMapper adminUserMapper;
    
    /**
     * 创建充值卡
     * 
     * @param request 创建请求
     * @param createdBy 创建者用户ID
     * @return 充值卡卡号
     */
    @Transactional(rollbackFor = Exception.class)
    public String createRechargeCard(CreateRechargeCardRequest request, String createdBy) {
        // 生成充值卡卡号：RC + 时间戳
        String cardNo = "RC" + System.currentTimeMillis();
        
        RechargeCard rechargeCard = new RechargeCard();
        rechargeCard.setCardNo(cardNo);
        rechargeCard.setAmount(request.getAmount());
        rechargeCard.setStatus("unused");
        rechargeCard.setCreatedBy(createdBy);
        rechargeCard.setExpireTime(request.getExpireTime());
        
        int result = rechargeCardMapper.insertRechargeCard(rechargeCard);
        if (result == 0) {
            throw new BusinessException("创建充值卡失败");
        }
        
        log.info("管理员创建充值卡成功，卡号: {}，面值: {}", cardNo, request.getAmount());
        return cardNo;
    }
    
    /**
     * 查询充值卡列表
     * 
     * @param queryDTO 查询条件
     * @return 充值卡列表
     */
    public List<RechargeCardManageDTO> getRechargeCardList(RechargeCardQueryDTO queryDTO) {
        List<Map<String, Object>> cards = rechargeCardMapper.selectRechargeCardList(queryDTO);
        return cards.stream().map(this::convertToRechargeCardManageDTO).collect(Collectors.toList());
    }
    
    /**
     * 删除充值卡（仅限未使用的卡）
     * 
     * @param cardNo 卡号
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteRechargeCard(String cardNo) {
        RechargeCard card = rechargeCardMapper.selectByCardNo(cardNo);
        if (card == null) {
            throw new BusinessException("充值卡不存在");
        }
        
        if (!"unused".equals(card.getStatus())) {
            throw new BusinessException("只能删除未使用的充值卡");
        }
        
        int result = rechargeCardMapper.deleteRechargeCard(cardNo);
        if (result == 0) {
            throw new BusinessException("删除充值卡失败");
        }
        
        log.info("管理员删除充值卡，卡号: {}", cardNo);
    }
    
    /**
     * 手动为用户充值（特殊情况）
     * 
     * @param request 充值请求
     * @param operatorId 操作员用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void manualRecharge(ManualRechargeRequest request, String operatorId) {
        User user = adminUserMapper.selectUserByUserId(request.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        BigDecimal balanceBefore = user.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(request.getAmount());
        
        // 更新用户余额
        int result = adminUserMapper.updateUserBalance(request.getUserId(), balanceAfter);
        if (result == 0) {
            throw new BusinessException("更新用户余额失败");
        }
        
        // 生成特殊的充值记录编号
        String recordNo = "MRR" + System.currentTimeMillis();
        
        // 创建充值记录
        RechargeRecord rechargeRecord = new RechargeRecord();
        rechargeRecord.setRecordNo(recordNo);
        rechargeRecord.setUserId(request.getUserId());
        rechargeRecord.setCardNo("MANUAL-" + operatorId); // 使用特殊卡号标识手动充值
        rechargeRecord.setAmount(request.getAmount());
        rechargeRecord.setBalanceBefore(balanceBefore);
        rechargeRecord.setBalanceAfter(balanceAfter);
        rechargeRecord.setRechargeTime(LocalDateTime.now());
        
        rechargeRecordMapper.insertRechargeRecord(rechargeRecord);
        
        log.info("管理员手动充值，用户ID: {}，金额: {}，备注: {}，操作员: {}", 
                request.getUserId(), request.getAmount(), request.getRemark(), operatorId);
    }
    
    /**
     * 查询充值记录列表
     * 
     * @param queryDTO 查询条件
     * @return 充值记录列表
     */
    public List<RechargeRecordManageDTO> getRechargeRecordList(FinancialQueryDTO queryDTO) {
        List<Map<String, Object>> records = rechargeRecordMapper.selectRechargeRecordList(queryDTO);
        return records.stream().map(this::convertToRechargeRecordManageDTO).collect(Collectors.toList());
    }
    
    /**
     * 查询消费记录列表
     * 
     * @param queryDTO 查询条件
     * @return 消费记录列表
     */
    public List<ConsumptionRecordManageDTO> getConsumptionRecordList(FinancialQueryDTO queryDTO) {
        List<Map<String, Object>> records = consumptionRecordMapper.selectConsumptionRecordList(queryDTO);
        return records.stream().map(this::convertToConsumptionRecordManageDTO).collect(Collectors.toList());
    }
    
    /**
     * 统计财务数据
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计数据
     */
    public Map<String, Object> getFinancialStatistics(String startTime, String endTime) {
        Map<String, Object> rechargeStats = rechargeRecordMapper.sumRechargeAmount(startTime, endTime);
        Map<String, Object> consumptionStats = consumptionRecordMapper.sumConsumptionAmount(startTime, endTime);
        
        rechargeStats.put("consumption_count", consumptionStats.get("count"));
        rechargeStats.put("consumption_amount", consumptionStats.get("total_amount"));
        
        return rechargeStats;
    }
    
    /**
     * 转换为充值卡管理DTO
     * 
     * @param cardMap 充值卡Map
     * @return 管理DTO
     */
    private RechargeCardManageDTO convertToRechargeCardManageDTO(Map<String, Object> cardMap) {
        return RechargeCardManageDTO.builder()
                .id(((Number) cardMap.get("id")).longValue())
                .cardNo((String) cardMap.get("card_no"))
                .amount((BigDecimal) cardMap.get("amount"))
                .status((String) cardMap.get("status"))
                .statusName(getCardStatusName((String) cardMap.get("status")))
                .usedByUserId((String) cardMap.get("used_by_user_id"))
                .usedByUserName((String) cardMap.get("used_by_user_name"))
                .usedTime((LocalDateTime) cardMap.get("used_time"))
                .createdBy((String) cardMap.get("created_by"))
                .createdByName((String) cardMap.get("created_by_name"))
                .expireTime((LocalDateTime) cardMap.get("expire_time"))
                .createTime((LocalDateTime) cardMap.get("create_time"))
                .updateTime((LocalDateTime) cardMap.get("update_time"))
                .build();
    }
    
    /**
     * 转换为充值记录管理DTO
     * 
     * @param recordMap 充值记录Map
     * @return 管理DTO
     */
    private RechargeRecordManageDTO convertToRechargeRecordManageDTO(Map<String, Object> recordMap) {
        return RechargeRecordManageDTO.builder()
                .id(((Number) recordMap.get("id")).longValue())
                .recordNo((String) recordMap.get("record_no"))
                .userId((String) recordMap.get("user_id"))
                .userName((String) recordMap.get("user_name"))
                .cardNo((String) recordMap.get("card_no"))
                .amount((BigDecimal) recordMap.get("amount"))
                .balanceBefore((BigDecimal) recordMap.get("balance_before"))
                .balanceAfter((BigDecimal) recordMap.get("balance_after"))
                .rechargeTime((LocalDateTime) recordMap.get("recharge_time"))
                .createTime((LocalDateTime) recordMap.get("create_time"))
                .build();
    }
    
    /**
     * 转换为消费记录管理DTO
     * 
     * @param recordMap 消费记录Map
     * @return 管理DTO
     */
    private ConsumptionRecordManageDTO convertToConsumptionRecordManageDTO(Map<String, Object> recordMap) {
        return ConsumptionRecordManageDTO.builder()
                .id(((Number) recordMap.get("id")).longValue())
                .recordNo((String) recordMap.get("record_no"))
                .userId((String) recordMap.get("user_id"))
                .userName((String) recordMap.get("user_name"))
                .consumptionType((String) recordMap.get("consumption_type"))
                .consumptionTypeName(getConsumptionTypeName((String) recordMap.get("consumption_type")))
                .amount((BigDecimal) recordMap.get("amount"))
                .balanceBefore((BigDecimal) recordMap.get("balance_before"))
                .balanceAfter((BigDecimal) recordMap.get("balance_after"))
                .parkingRecordNo((String) recordMap.get("parking_record_no"))
                .description((String) recordMap.get("description"))
                .consumptionTime((LocalDateTime) recordMap.get("consumption_time"))
                .createTime((LocalDateTime) recordMap.get("create_time"))
                .build();
    }
    
    /**
     * 获取充值卡状态中文名
     * 
     * @param status 状态
     * @return 状态中文名
     */
    private String getCardStatusName(String status) {
        switch (status) {
            case "unused":
                return "未使用";
            case "used":
                return "已使用";
            case "expired":
                return "已过期";
            default:
                return "未知";
        }
    }
    
    /**
     * 获取消费类型中文名
     * 
     * @param consumptionType 消费类型
     * @return 消费类型中文名
     */
    private String getConsumptionTypeName(String consumptionType) {
        switch (consumptionType) {
            case "parking":
                return "停车";
            case "renew":
                return "续费";
            case "overtime":
                return "超时";
            default:
                return "未知";
        }
    }
}

