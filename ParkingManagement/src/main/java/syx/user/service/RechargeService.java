package syx.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import syx.common.exception.BusinessException;
import syx.common.login.entity.User;
import syx.common.login.mapper.UserMapper;
import syx.user.dto.RechargeRequest;
import syx.user.dto.RechargeResponse;
import syx.user.entity.RechargeCard;
import syx.user.entity.RechargeRecord;
import syx.user.mapper.RechargeCardMapper;
import syx.user.mapper.RechargeRecordMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * 充值服务类
 * 处理用户充值相关业务
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RechargeService {
    
    private final UserMapper userMapper;
    private final RechargeCardMapper rechargeCardMapper;
    private final RechargeRecordMapper rechargeRecordMapper;
    
    /**
     * 查询充值卡信息（不实际充值，仅供查看）
     * 
     * @param cardNo 充值卡卡号
     * @return 充值卡信息
     */
    public RechargeCard getRechargeCardInfo(String cardNo) {
        log.info("查询充值卡信息，卡号：{}", cardNo);
        
        RechargeCard card = rechargeCardMapper.selectByCardNo(cardNo);
        if (card == null) {
            throw new BusinessException("充值卡不存在");
        }
        
        return card;
    }
    
    /**
     * 充值
     * 
     * @param userId 用户ID
     * @param request 充值请求
     * @return 充值响应
     */
    @Transactional(rollbackFor = Exception.class)
    public RechargeResponse recharge(String userId, RechargeRequest request) {
        log.info("用户充值，用户ID：{}，充值卡号：{}", userId, request.getCardNo());
        
        // 1. 查询用户信息
        User user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 2. 查询充值卡信息
        RechargeCard card = rechargeCardMapper.selectByCardNo(request.getCardNo());
        if (card == null) {
            throw new BusinessException("充值卡不存在");
        }
        
        // 3. 检查充值卡状态
        if ("used".equals(card.getStatus())) {
            throw new BusinessException("该充值卡已被使用");
        }
        if ("expired".equals(card.getStatus())) {
            throw new BusinessException("该充值卡已过期");
        }
        
        // 4. 检查充值卡是否过期
        if (card.getExpireTime() != null && card.getExpireTime().isBefore(LocalDateTime.now())) {
            // 更新充值卡状态为已过期
            card.setStatus("expired");
            rechargeCardMapper.updateStatus(card);
            throw new BusinessException("该充值卡已过期");
        }
        
        // 5. 计算新余额
        BigDecimal oldBalance = user.getBalance();
        BigDecimal newBalance = oldBalance.add(card.getAmount());
        
        // 6. 更新用户余额
        userMapper.updateBalance(userId, newBalance);
        
        // 7. 更新充值卡状态为已使用
        card.setStatus("used");
        card.setUsedByUserId(userId);
        card.setUsedTime(LocalDateTime.now());
        rechargeCardMapper.updateStatus(card);
        
        // 8. 创建充值记录
        String recordNo = generateRechargeRecordNo();
        LocalDateTime now = LocalDateTime.now();
        
        RechargeRecord record = new RechargeRecord();
        record.setRecordNo(recordNo);
        record.setUserId(userId);
        record.setCardNo(request.getCardNo());
        record.setAmount(card.getAmount());
        record.setBalanceBefore(oldBalance);
        record.setBalanceAfter(newBalance);
        record.setRechargeTime(now);
        
        rechargeRecordMapper.insert(record);
        
        log.info("充值成功，用户ID：{}，充值金额：{}元，新余额：{}元", 
                userId, card.getAmount(), newBalance);
        
        // 9. 构建响应
        long rechargeTimeMillis = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        
        return RechargeResponse.builder()
                .amount(card.getAmount())
                .balanceBefore(oldBalance)
                .balanceAfter(newBalance)
                .rechargeTime(rechargeTimeMillis)
                .build();
    }
    
    /**
     * 生成充值记录编号
     * 格式：RR + yyyyMMddHHmmss + 随机3位数字
     * 
     * @return 记录编号
     */
    private String generateRechargeRecordNo() {
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int) (Math.random() * 900) + 100;
        return "RR" + timeStr + random;
    }
}

