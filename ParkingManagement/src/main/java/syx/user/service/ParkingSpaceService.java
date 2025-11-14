package syx.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import syx.user.dto.ParkingSpaceDTO;
import syx.user.dto.ParkingSpaceQueryDTO;
import syx.user.entity.ParkingSpace;
import syx.user.mapper.ParkingSpaceMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 车位服务类
 * 处理车位查看相关业务
 * 
 * @author syx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ParkingSpaceService {
    
    private final ParkingSpaceMapper parkingSpaceMapper;
    
    // 车位类型映射
    private static final Map<String, String> SPACE_TYPE_MAP = new HashMap<String, String>() {{
        put("standard", "标准车位");
        put("large", "大型车位");
        put("disabled", "残疾人车位");
        put("vip", "VIP车位");
    }};
    
    // 车位状态映射
    private static final Map<String, String> SPACE_STATUS_MAP = new HashMap<String, String>() {{
        put("available", "空闲");
        put("occupied", "占用");
        put("fault", "故障");
        put("maintenance", "维护中");
    }};
    
    /**
     * 查询车位列表（支持筛选）
     * 
     * @param query 查询条件
     * @return 车位列表
     */
    public List<ParkingSpaceDTO> getParkingSpaceList(ParkingSpaceQueryDTO query) {
        log.info("查询车位列表，查询条件：{}", query);
        
        List<ParkingSpace> spaces = parkingSpaceMapper.selectList(query);
        
        return spaces.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 查询所有空闲车位
     * 
     * @return 空闲车位列表
     */
    public List<ParkingSpaceDTO> getAvailableSpaces() {
        log.info("查询所有空闲车位");
        
        List<ParkingSpace> spaces = parkingSpaceMapper.selectAvailableSpaces();
        
        return spaces.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据车位编号查询车位详情
     * 
     * @param spaceNo 车位编号
     * @return 车位详情
     */
    public ParkingSpaceDTO getParkingSpaceDetail(String spaceNo) {
        log.info("查询车位详情，车位编号：{}", spaceNo);
        
        ParkingSpace space = parkingSpaceMapper.selectBySpaceNo(spaceNo);
        return space != null ? convertToDTO(space) : null;
    }
    
    /**
     * 将实体转换为DTO
     * 
     * @param space 车位实体
     * @return 车位DTO
     */
    private ParkingSpaceDTO convertToDTO(ParkingSpace space) {
        return ParkingSpaceDTO.builder()
                .spaceNo(space.getSpaceNo())
                .spaceName(space.getSpaceName())
                .spaceType(space.getSpaceType())
                .spaceTypeName(SPACE_TYPE_MAP.getOrDefault(space.getSpaceType(), space.getSpaceType()))
                .area(space.getArea())
                .pricePerHour(space.getPricePerHour())
                .status(space.getStatus())
                .statusName(SPACE_STATUS_MAP.getOrDefault(space.getStatus(), space.getStatus()))
                .description(space.getDescription())
                .build();
    }
}

