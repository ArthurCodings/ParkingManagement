package syx.admin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.admin.dto.FinancialQueryDTO;

import java.util.List;
import java.util.Map;

/**
 * 管理员消费记录管理Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface AdminConsumptionRecordMapper {
    
    /**
     * 查询消费记录列表（支持条件筛选）
     * 
     * @param queryDTO 查询条件
     * @return 消费记录列表（包含用户姓名等关联信息）
     */
    List<Map<String, Object>> selectConsumptionRecordList(@Param("query") FinancialQueryDTO queryDTO);
    
    /**
     * 根据用户ID查询消费记录
     * 
     * @param userId 用户ID
     * @return 消费记录列表
     */
    List<Map<String, Object>> selectByUserId(@Param("userId") String userId);
    
    /**
     * 统计今日收入
     * 
     * @return 今日收入
     */
    Map<String, Object> sumTodayIncome();
    
    /**
     * 统计消费总额
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 消费总额
     */
    Map<String, Object> sumConsumptionAmount(@Param("startTime") String startTime, 
                                               @Param("endTime") String endTime);
    
    /**
     * 按日期统计收入
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计数据
     */
    List<Map<String, Object>> sumIncomeByDate(@Param("startDate") String startDate, 
                                                @Param("endDate") String endDate);
}

