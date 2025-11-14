package syx.admin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.admin.dto.FinancialQueryDTO;
import syx.user.entity.RechargeRecord;

import java.util.List;
import java.util.Map;

/**
 * 管理员充值记录管理Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface AdminRechargeRecordMapper {
    
    /**
     * 插入充值记录
     * 
     * @param rechargeRecord 充值记录
     * @return 影响行数
     */
    int insertRechargeRecord(RechargeRecord rechargeRecord);
    
    /**
     * 查询充值记录列表（支持条件筛选）
     * 
     * @param queryDTO 查询条件
     * @return 充值记录列表（包含用户姓名等关联信息）
     */
    List<Map<String, Object>> selectRechargeRecordList(@Param("query") FinancialQueryDTO queryDTO);
    
    /**
     * 根据用户ID查询充值记录
     * 
     * @param userId 用户ID
     * @return 充值记录列表
     */
    List<Map<String, Object>> selectByUserId(@Param("userId") String userId);
    
    /**
     * 统计充值总额
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 充值总额
     */
    Map<String, Object> sumRechargeAmount(@Param("startTime") String startTime, 
                                            @Param("endTime") String endTime);
}

