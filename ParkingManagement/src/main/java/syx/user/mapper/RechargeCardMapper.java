package syx.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.user.entity.RechargeCard;

/**
 * 充值卡Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface RechargeCardMapper {
    
    /**
     * 根据卡号查询充值卡信息
     * 
     * @param cardNo 卡号
     * @return 充值卡信息
     */
    RechargeCard selectByCardNo(@Param("cardNo") String cardNo);
    
    /**
     * 更新充值卡状态（使用充值卡）
     * 
     * @param card 充值卡信息
     * @return 影响行数
     */
    int updateStatus(RechargeCard card);
}

