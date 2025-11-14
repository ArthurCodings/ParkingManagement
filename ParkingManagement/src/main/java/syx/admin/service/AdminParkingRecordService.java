package syx.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import syx.admin.dto.ParkingRecordManageDTO;
import syx.admin.dto.ParkingRecordQueryDTO;
import syx.admin.mapper.AdminParkingRecordMapper;
import syx.admin.mapper.AdminParkingSpaceMapper;
import syx.common.exception.BusinessException;
import syx.user.entity.ParkingRecord;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员停车记录管理服务类
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminParkingRecordService {
    
    private final AdminParkingRecordMapper parkingRecordMapper;
    private final AdminParkingSpaceMapper parkingSpaceMapper;
    
    /**
     * 查询停车记录列表
     * 
     * @param queryDTO 查询条件
     * @return 停车记录列表
     */
    public List<ParkingRecordManageDTO> getParkingRecordList(ParkingRecordQueryDTO queryDTO) {
        List<Map<String, Object>> records = parkingRecordMapper.selectParkingRecordList(queryDTO);
        return records.stream().map(this::convertToManageDTO).collect(Collectors.toList());
    }
    
    /**
     * 查询当前正在停车的记录
     * 
     * @return 停车记录列表
     */
    public List<ParkingRecordManageDTO> getCurrentParkingList() {
        List<Map<String, Object>> records = parkingRecordMapper.selectCurrentParkingList();
        return records.stream().map(this::convertToManageDTO).collect(Collectors.toList());
    }
    
    /**
     * 查询停车记录详情
     * 
     * @param recordNo 记录编号
     * @return 停车记录详情
     */
    public ParkingRecordManageDTO getParkingRecordDetail(String recordNo) {
        ParkingRecord record = parkingRecordMapper.selectByRecordNo(recordNo);
        if (record == null) {
            throw new BusinessException("停车记录不存在");
        }
        
        // 需要查询用户姓名和车位名称
        ParkingRecordQueryDTO queryDTO = new ParkingRecordQueryDTO();
        List<Map<String, Object>> records = parkingRecordMapper.selectParkingRecordList(queryDTO);
        
        Map<String, Object> recordMap = records.stream()
                .filter(r -> recordNo.equals(r.get("record_no")))
                .findFirst()
                .orElseThrow(() -> new BusinessException("停车记录不存在"));
        
        return convertToManageDTO(recordMap);
    }
    
    /**
     * 强制离场
     * 
     * @param recordNo 记录编号
     * @param remark 备注
     */
    @Transactional(rollbackFor = Exception.class)
    public void forceLeave(String recordNo, String remark) {
        ParkingRecord record = parkingRecordMapper.selectByRecordNo(recordNo);
        if (record == null) {
            throw new BusinessException("停车记录不存在");
        }
        
        if (!"parking".equals(record.getStatus())) {
            throw new BusinessException("该停车记录已结束，无法强制离场");
        }
        
        // 更新停车记录
        record.setEndTime(LocalDateTime.now());
        record.setStatus("forced_leave");
        record.setRemark(remark);
        
        // 计算实际停车时长和费用（暂不处理超时费用，仅按计划费用）
        record.setActualHours(record.getPlannedHours());
        record.setActualFee(record.getPlannedFee());
        
        int result = parkingRecordMapper.updateParkingRecord(record);
        if (result == 0) {
            throw new BusinessException("强制离场失败");
        }
        
        // 更新车位状态为空闲
        parkingSpaceMapper.updateParkingSpaceStatus(record.getSpaceNo(), "available");
        
        log.info("管理员强制离场，记录编号: {}，备注: {}", recordNo, remark);
    }
    
    /**
     * 转换为管理DTO
     * 
     * @param recordMap 记录Map
     * @return 管理DTO
     */
    private ParkingRecordManageDTO convertToManageDTO(Map<String, Object> recordMap) {
        return ParkingRecordManageDTO.builder()
                .id(((Number) recordMap.get("id")).longValue())
                .recordNo((String) recordMap.get("record_no"))
                .userId((String) recordMap.get("user_id"))
                .userName((String) recordMap.get("user_name"))
                .spaceNo((String) recordMap.get("space_no"))
                .spaceName((String) recordMap.get("space_name"))
                .licensePlate((String) recordMap.get("license_plate"))
                .startTime((LocalDateTime) recordMap.get("start_time"))
                .endTime((LocalDateTime) recordMap.get("end_time"))
                .plannedHours((Integer) recordMap.get("planned_hours"))
                .actualHours((Integer) recordMap.get("actual_hours"))
                .plannedFee((BigDecimal) recordMap.get("planned_fee"))
                .actualFee((BigDecimal) recordMap.get("actual_fee"))
                .overtimeFee((BigDecimal) recordMap.get("overtime_fee"))
                .status((String) recordMap.get("status"))
                .statusName(getStatusName((String) recordMap.get("status")))
                .remark((String) recordMap.get("remark"))
                .createTime((LocalDateTime) recordMap.get("create_time"))
                .updateTime((LocalDateTime) recordMap.get("update_time"))
                .build();
    }
    
    /**
     * 获取状态中文名
     * 
     * @param status 状态
     * @return 状态中文名
     */
    private String getStatusName(String status) {
        switch (status) {
            case "parking":
                return "停车中";
            case "completed":
                return "已完成";
            case "overtime":
                return "超时";
            case "forced_leave":
                return "强制离场";
            default:
                return "未知";
        }
    }
}

