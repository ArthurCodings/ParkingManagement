package syx.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import syx.admin.dto.CreateParkingSpaceRequest;
import syx.admin.dto.ParkingSpaceManageDTO;
import syx.admin.dto.UpdateParkingSpaceRequest;
import syx.admin.mapper.AdminParkingSpaceMapper;
import syx.common.exception.BusinessException;
import syx.user.entity.ParkingSpace;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理员车位管理服务类
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminParkingSpaceService {
    
    private final AdminParkingSpaceMapper parkingSpaceMapper;
    
    /**
     * 创建车位
     * 
     * @param request 创建请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void createParkingSpace(CreateParkingSpaceRequest request) {
        // 检查车位编号是否已存在
        ParkingSpace existing = parkingSpaceMapper.selectBySpaceNo(request.getSpaceNo());
        if (existing != null) {
            throw new BusinessException("车位编号已存在");
        }
        
        ParkingSpace parkingSpace = new ParkingSpace();
        parkingSpace.setSpaceNo(request.getSpaceNo());
        parkingSpace.setSpaceName(request.getSpaceName());
        parkingSpace.setSpaceType(request.getSpaceType());
        parkingSpace.setArea(request.getArea());
        parkingSpace.setPricePerHour(request.getPricePerHour());
        parkingSpace.setDescription(request.getDescription());
        parkingSpace.setStatus("available");
        
        int result = parkingSpaceMapper.insertParkingSpace(parkingSpace);
        if (result == 0) {
            throw new BusinessException("创建车位失败");
        }
        
        log.info("管理员创建车位成功，车位编号: {}", request.getSpaceNo());
    }
    
    /**
     * 查询车位列表
     * 
     * @param area 区域
     * @param status 状态
     * @param spaceType 车位类型
     * @return 车位列表
     */
    public List<ParkingSpaceManageDTO> getParkingSpaceList(String area, String status, String spaceType) {
        List<ParkingSpace> spaces = parkingSpaceMapper.selectParkingSpaceList(area, status, spaceType);
        return spaces.stream().map(this::convertToManageDTO).collect(Collectors.toList());
    }
    
    /**
     * 查询车位详情
     * 
     * @param spaceNo 车位编号
     * @return 车位详情
     */
    public ParkingSpaceManageDTO getParkingSpaceDetail(String spaceNo) {
        ParkingSpace parkingSpace = parkingSpaceMapper.selectBySpaceNo(spaceNo);
        if (parkingSpace == null) {
            throw new BusinessException("车位不存在");
        }
        return convertToManageDTO(parkingSpace);
    }
    
    /**
     * 更新车位信息
     * 
     * @param spaceNo 车位编号
     * @param request 更新请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateParkingSpace(String spaceNo, UpdateParkingSpaceRequest request) {
        ParkingSpace parkingSpace = parkingSpaceMapper.selectBySpaceNo(spaceNo);
        if (parkingSpace == null) {
            throw new BusinessException("车位不存在");
        }
        
        parkingSpace.setSpaceName(request.getSpaceName());
        parkingSpace.setSpaceType(request.getSpaceType());
        parkingSpace.setArea(request.getArea());
        parkingSpace.setPricePerHour(request.getPricePerHour());
        parkingSpace.setStatus(request.getStatus());
        parkingSpace.setDescription(request.getDescription());
        
        int result = parkingSpaceMapper.updateParkingSpace(parkingSpace);
        if (result == 0) {
            throw new BusinessException("更新车位信息失败");
        }
        
        log.info("管理员更新车位信息成功，车位编号: {}", spaceNo);
    }
    
    /**
     * 更新车位状态
     * 
     * @param spaceNo 车位编号
     * @param status 状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateParkingSpaceStatus(String spaceNo, String status) {
        ParkingSpace parkingSpace = parkingSpaceMapper.selectBySpaceNo(spaceNo);
        if (parkingSpace == null) {
            throw new BusinessException("车位不存在");
        }
        
        int result = parkingSpaceMapper.updateParkingSpaceStatus(spaceNo, status);
        if (result == 0) {
            throw new BusinessException("更新车位状态失败");
        }
        
        log.info("管理员更新车位状态，车位编号: {}，新状态: {}", spaceNo, status);
    }
    
    /**
     * 删除车位（仅限空闲状态）
     * 
     * @param spaceNo 车位编号
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteParkingSpace(String spaceNo) {
        ParkingSpace parkingSpace = parkingSpaceMapper.selectBySpaceNo(spaceNo);
        if (parkingSpace == null) {
            throw new BusinessException("车位不存在");
        }
        
        if (!"available".equals(parkingSpace.getStatus())) {
            throw new BusinessException("只能删除空闲状态的车位");
        }
        
        int result = parkingSpaceMapper.deleteParkingSpace(spaceNo);
        if (result == 0) {
            throw new BusinessException("删除车位失败");
        }
        
        log.info("管理员删除车位，车位编号: {}", spaceNo);
    }
    
    /**
     * 转换为管理DTO
     * 
     * @param parkingSpace 车位实体
     * @return 管理DTO
     */
    private ParkingSpaceManageDTO convertToManageDTO(ParkingSpace parkingSpace) {
        return ParkingSpaceManageDTO.builder()
                .id(parkingSpace.getId())
                .spaceNo(parkingSpace.getSpaceNo())
                .spaceName(parkingSpace.getSpaceName())
                .spaceType(parkingSpace.getSpaceType())
                .spaceTypeName(getSpaceTypeName(parkingSpace.getSpaceType()))
                .area(parkingSpace.getArea())
                .pricePerHour(parkingSpace.getPricePerHour())
                .status(parkingSpace.getStatus())
                .statusName(getStatusName(parkingSpace.getStatus()))
                .description(parkingSpace.getDescription())
                .createTime(parkingSpace.getCreateTime())
                .updateTime(parkingSpace.getUpdateTime())
                .build();
    }
    
    /**
     * 获取车位类型中文名
     * 
     * @param spaceType 车位类型
     * @return 车位类型中文名
     */
    private String getSpaceTypeName(String spaceType) {
        switch (spaceType) {
            case "standard":
                return "标准车位";
            case "large":
                return "大型车位";
            case "disabled":
                return "残疾人车位";
            case "vip":
                return "VIP车位";
            default:
                return "未知";
        }
    }
    
    /**
     * 获取状态中文名
     * 
     * @param status 状态
     * @return 状态中文名
     */
    private String getStatusName(String status) {
        switch (status) {
            case "available":
                return "空闲";
            case "occupied":
                return "占用";
            case "fault":
                return "故障";
            case "maintenance":
                return "维护中";
            default:
                return "未知";
        }
    }
}

