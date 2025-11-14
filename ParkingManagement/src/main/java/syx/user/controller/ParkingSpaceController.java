package syx.user.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import syx.common.utils.Result;
import syx.user.dto.ParkingSpaceDTO;
import syx.user.dto.ParkingSpaceQueryDTO;
import syx.user.service.ParkingSpaceService;

import java.util.List;

/**
 * 车位控制器
 * 处理车位查看相关接口
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/user/parking-spaces")
@RequiredArgsConstructor
public class ParkingSpaceController {
    
    private final ParkingSpaceService parkingSpaceService;
    
    /**
     * 查询车位列表（支持筛选）
     * 
     * @param query 查询条件
     * @return 车位列表
     */
    @GetMapping
    public Result<List<ParkingSpaceDTO>> getParkingSpaceList(ParkingSpaceQueryDTO query) {
        log.info("查询车位列表，查询条件：{}", query);
        
        List<ParkingSpaceDTO> spaceList = parkingSpaceService.getParkingSpaceList(query);
        return Result.success(spaceList);
    }
    
    /**
     * 查询所有空闲车位
     * 
     * @return 空闲车位列表
     */
    @GetMapping("/available")
    public Result<List<ParkingSpaceDTO>> getAvailableSpaces() {
        log.info("查询所有空闲车位");
        
        List<ParkingSpaceDTO> spaceList = parkingSpaceService.getAvailableSpaces();
        return Result.success(spaceList);
    }
    
    /**
     * 查询车位详情
     * 
     * @param spaceNo 车位编号
     * @return 车位详情
     */
    @GetMapping("/{spaceNo}")
    public Result<ParkingSpaceDTO> getParkingSpaceDetail(@PathVariable String spaceNo) {
        log.info("查询车位详情，车位编号：{}", spaceNo);
        
        ParkingSpaceDTO spaceDetail = parkingSpaceService.getParkingSpaceDetail(spaceNo);
        return Result.success(spaceDetail);
    }
}

