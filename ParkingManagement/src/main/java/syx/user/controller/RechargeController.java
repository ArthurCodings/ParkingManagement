package syx.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import syx.common.utils.Result;
import syx.common.utils.SecurityUtils;
import syx.user.dto.RechargeRequest;
import syx.user.dto.RechargeResponse;
import syx.user.entity.RechargeCard;
import syx.user.service.RechargeService;

/**
 * 充值控制器
 * 处理充值相关接口
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/user/recharge")
@RequiredArgsConstructor
public class RechargeController {
    
    private final RechargeService rechargeService;
    
    /**
     * 查询充值卡信息
     * 
     * @param cardNo 充值卡卡号
     * @return 充值卡信息
     */
    @GetMapping("/card/{cardNo}")
    public Result<RechargeCard> getRechargeCardInfo(@PathVariable String cardNo) {
        log.info("查询充值卡信息，卡号：{}", cardNo);
        
        RechargeCard card = rechargeService.getRechargeCardInfo(cardNo);
        return Result.success(card);
    }
    
    /**
     * 充值
     * 
     * @param request 充值请求
     * @return 充值响应
     */
    @PostMapping
    public Result<RechargeResponse> recharge(@Valid @RequestBody RechargeRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("用户充值，用户ID：{}，充值卡号：{}", userId, request.getCardNo());
        
        RechargeResponse response = rechargeService.recharge(userId, request);
        return Result.success("充值成功", response);
    }
}

