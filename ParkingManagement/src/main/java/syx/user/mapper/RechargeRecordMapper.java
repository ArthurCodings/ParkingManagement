package syx.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.user.entity.RechargeRecord;

import java.util.List;

/**
 * 充值记录Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface RechargeRecordMapper {
    
    /**
     * 插入充值记录
     * 
     * @param record 充值记录
     * @return 影响行数
     */
    int insert(RechargeRecord record);
    
    /**
     * 查询用户的充值记录列表
     * 
     * @param userId 用户ID
     * @return 充值记录列表
     */
    List<RechargeRecord> selectListByUserId(@Param("userId") String userId);
}

