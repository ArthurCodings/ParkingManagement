package syx.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import syx.user.entity.ConsumptionRecord;

/**
 * 消费记录Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface ConsumptionRecordMapper {
    
    /**
     * 插入消费记录
     * 
     * @param record 消费记录
     * @return 影响行数
     */
    int insert(ConsumptionRecord record);
}

