package syx.admin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import syx.admin.dto.RechargeCardQueryDTO;
import syx.user.entity.RechargeCard;

import java.util.List;
import java.util.Map;

/**
 * 管理员充值卡管理Mapper接口
 * 
 * @author syx
 */
@Mapper
public interface AdminRechargeCardMapper {
    
    /**
     * 插入充值卡
     * 
     * @param rechargeCard 充值卡信息
     * @return 影响行数
     */
    int insertRechargeCard(RechargeCard rechargeCard);
    
    /**
     * 根据卡号查询充值卡
     * 
     * @param cardNo 卡号
     * @return 充值卡信息
     */
    RechargeCard selectByCardNo(@Param("cardNo") String cardNo);
    
    /**
     * 查询充值卡列表（支持条件筛选）
     * 
     * @param queryDTO 查询条件
     * @return 充值卡列表（包含用户姓名等关联信息）
     */
    List<Map<String, Object>> selectRechargeCardList(@Param("query") RechargeCardQueryDTO queryDTO);
    
    /**
     * 更新充值卡状态
     * 
     * @param cardNo 卡号
     * @param status 状态
     * @return 影响行数
     */
    int updateRechargeCardStatus(@Param("cardNo") String cardNo, @Param("status") String status);
    
    /**
     * 删除充值卡（仅限未使用的卡）
     * 
     * @param cardNo 卡号
     * @return 影响行数
     */
    int deleteRechargeCard(@Param("cardNo") String cardNo);
    
    /**
     * 统计充值卡数量
     * 
     * @param status 状态（可选）
     * @return 充值卡数量
     */
    int countRechargeCards(@Param("status") String status);
}

