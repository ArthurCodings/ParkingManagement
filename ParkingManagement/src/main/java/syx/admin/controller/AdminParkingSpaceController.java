package syx.admin.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import syx.admin.dto.CreateParkingSpaceRequest;
import syx.admin.dto.ParkingSpaceManageDTO;
import syx.admin.dto.UpdateParkingSpaceRequest;
import syx.admin.service.AdminParkingSpaceService;
import syx.common.utils.Result;

import java.util.List;

/**
 * 管理员车位管理控制器
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/parking-spaces")
@RequiredArgsConstructor
public class AdminParkingSpaceController {
    
    private final AdminParkingSpaceService parkingSpaceService;
    
    /**
     * 创建车位
     * 
     * @param request 创建请求
     * @return 操作结果
     */
    @PostMapping
    public Result<String> createParkingSpace(@RequestBody CreateParkingSpaceRequest request) {
        log.info("管理员创建车位，请求: {}", request);
        parkingSpaceService.createParkingSpace(request);
        return Result.success("创建车位成功");
    }
    
    /**
     * 查询车位列表
     * 
     * @param area 区域
     * @param status 状态
     * @param spaceType 车位类型
     * @return 车位列表
     */
    @GetMapping
    public Result<List<ParkingSpaceManageDTO>> getParkingSpaceList(
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String spaceType) {
        log.info("管理员查询车位列表，区域: {}，状态: {}，类型: {}", area, status, spaceType);
        List<ParkingSpaceManageDTO> spaces = parkingSpaceService.getParkingSpaceList(area, status, spaceType);
        return Result.success(spaces);
    }
    
    /**
     * 查询车位详情
     * 
     * @param spaceNo 车位编号
     * @return 车位详情
     */
    @GetMapping("/{spaceNo}")
    public Result<ParkingSpaceManageDTO> getParkingSpaceDetail(@PathVariable String spaceNo) {
        log.info("管理员查询车位详情，车位编号: {}", spaceNo);
        ParkingSpaceManageDTO space = parkingSpaceService.getParkingSpaceDetail(spaceNo);
        return Result.success(space);
    }
    
    /**
     * 更新车位信息
     * 
     * @param spaceNo 车位编号
     * @param request 更新请求
     * @return 操作结果
     */
    @PutMapping("/{spaceNo}")
    public Result<String> updateParkingSpace(@PathVariable String spaceNo, @RequestBody UpdateParkingSpaceRequest request) {
        log.info("管理员更新车位信息，车位编号: {}，请求: {}", spaceNo, request);
        parkingSpaceService.updateParkingSpace(spaceNo, request);
        return Result.success("更新车位成功");
    }
    
    /**
     * 更新车位状态
     * 
     * @param spaceNo 车位编号
     * @param status 状态
     * @return 操作结果
     */
    @PutMapping("/{spaceNo}/status")
    public Result<String> updateParkingSpaceStatus(@PathVariable String spaceNo, @RequestParam String status) {
        log.info("管理员更新车位状态，车位编号: {}，新状态: {}", spaceNo, status);
        parkingSpaceService.updateParkingSpaceStatus(spaceNo, status);
        return Result.success("更新车位状态成功");
    }
    
    /**
     * 删除车位
     * 
     * @param spaceNo 车位编号
     * @return 操作结果
     */
    @DeleteMapping("/{spaceNo}")
    public Result<String> deleteParkingSpace(@PathVariable String spaceNo) {
        log.info("管理员删除车位，车位编号: {}", spaceNo);
        parkingSpaceService.deleteParkingSpace(spaceNo);
        return Result.success("删除车位成功");
    }
}

