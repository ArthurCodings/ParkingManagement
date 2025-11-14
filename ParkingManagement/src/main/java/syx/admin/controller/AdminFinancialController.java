package syx.admin.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import syx.admin.dto.*;
import syx.admin.service.AdminFinancialService;
import syx.common.utils.Result;
import syx.common.utils.SecurityUtils;

import java.util.List;
import java.util.Map;

/**
 * 管理员财务管理控制器
 * 包括充值卡管理、充值记录、消费记录等
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/financial")
@RequiredArgsConstructor
public class AdminFinancialController {
    
    private final AdminFinancialService financialService;
    
    /**
     * 创建充值卡
     * 
     * @param request 创建请求
     * @return 充值卡卡号
     */
    @PostMapping("/recharge-cards")
    public Result<String> createRechargeCard(@RequestBody CreateRechargeCardRequest request) {
        String createdBy = SecurityUtils.getCurrentUserId();
        log.info("管理员创建充值卡，面值: {}，创建者: {}", request.getAmount(), createdBy);
        String cardNo = financialService.createRechargeCard(request, createdBy);
        return Result.success("创建充值卡成功", cardNo);
    }
    
    /**
     * 查询充值卡列表
     * 
     * @param queryDTO 查询条件
     * @return 充值卡列表
     */
    @GetMapping("/recharge-cards")
    public Result<List<RechargeCardManageDTO>> getRechargeCardList(RechargeCardQueryDTO queryDTO) {
        log.info("管理员查询充值卡列表，查询条件: {}", queryDTO);
        List<RechargeCardManageDTO> cards = financialService.getRechargeCardList(queryDTO);
        return Result.success(cards);
    }
    
    /**
     * 删除充值卡
     * 
     * @param cardNo 卡号
     * @return 操作结果
     */
    @DeleteMapping("/recharge-cards/{cardNo}")
    public Result<String> deleteRechargeCard(@PathVariable String cardNo) {
        log.info("管理员删除充值卡，卡号: {}", cardNo);
        financialService.deleteRechargeCard(cardNo);
        return Result.success("删除充值卡成功");
    }
    
    /**
     * 手动为用户充值
     * 
     * @param request 充值请求
     * @return 操作结果
     */
    @PostMapping("/manual-recharge")
    public Result<String> manualRecharge(@RequestBody ManualRechargeRequest request) {
        String operatorId = SecurityUtils.getCurrentUserId();
        log.info("管理员手动充值，用户ID: {}，金额: {}，操作员: {}", request.getUserId(), request.getAmount(), operatorId);
        financialService.manualRecharge(request, operatorId);
        return Result.success("手动充值成功");
    }
    
    /**
     * 查询充值记录列表
     * 
     * @param queryDTO 查询条件
     * @return 充值记录列表
     */
    @GetMapping("/recharge-records")
    public Result<List<RechargeRecordManageDTO>> getRechargeRecordList(FinancialQueryDTO queryDTO) {
        log.info("管理员查询充值记录列表，查询条件: {}", queryDTO);
        List<RechargeRecordManageDTO> records = financialService.getRechargeRecordList(queryDTO);
        return Result.success(records);
    }
    
    /**
     * 查询消费记录列表
     * 
     * @param queryDTO 查询条件
     * @return 消费记录列表
     */
    @GetMapping("/consumption-records")
    public Result<List<ConsumptionRecordManageDTO>> getConsumptionRecordList(FinancialQueryDTO queryDTO) {
        log.info("管理员查询消费记录列表，查询条件: {}", queryDTO);
        List<ConsumptionRecordManageDTO> records = financialService.getConsumptionRecordList(queryDTO);
        return Result.success(records);
    }
    
    /**
     * 统计财务数据
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getFinancialStatistics(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        log.info("管理员查询财务统计，开始时间: {}，结束时间: {}", startTime, endTime);
        Map<String, Object> statistics = financialService.getFinancialStatistics(startTime, endTime);
        return Result.success(statistics);
    }
}

