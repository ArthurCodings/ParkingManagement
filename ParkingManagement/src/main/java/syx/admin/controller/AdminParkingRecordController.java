package syx.admin.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import syx.admin.dto.ForceLeaveRequest;
import syx.admin.dto.ParkingRecordManageDTO;
import syx.admin.dto.ParkingRecordQueryDTO;
import syx.admin.service.AdminParkingRecordService;
import syx.common.utils.Result;

import java.util.List;

/**
 * 管理员停车记录管理控制器
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/parking-records")
@RequiredArgsConstructor
public class AdminParkingRecordController {
    
    private final AdminParkingRecordService parkingRecordService;
    
    /**
     * 查询停车记录列表
     * 
     * @param queryDTO 查询条件
     * @return 停车记录列表
     */
    @GetMapping
    public Result<List<ParkingRecordManageDTO>> getParkingRecordList(ParkingRecordQueryDTO queryDTO) {
        log.info("管理员查询停车记录列表，查询条件: {}", queryDTO);
        List<ParkingRecordManageDTO> records = parkingRecordService.getParkingRecordList(queryDTO);
        return Result.success(records);
    }
    
    /**
     * 查询当前正在停车的记录
     * 
     * @return 停车记录列表
     */
    @GetMapping("/current")
    public Result<List<ParkingRecordManageDTO>> getCurrentParkingList() {
        log.info("管理员查询当前正在停车的记录");
        List<ParkingRecordManageDTO> records = parkingRecordService.getCurrentParkingList();
        return Result.success(records);
    }
    
    /**
     * 查询停车记录详情
     * 
     * @param recordNo 记录编号
     * @return 停车记录详情
     */
    @GetMapping("/{recordNo}")
    public Result<ParkingRecordManageDTO> getParkingRecordDetail(@PathVariable String recordNo) {
        log.info("管理员查询停车记录详情，记录编号: {}", recordNo);
        ParkingRecordManageDTO record = parkingRecordService.getParkingRecordDetail(recordNo);
        return Result.success(record);
    }
    
    /**
     * 强制离场
     * 
     * @param request 强制离场请求
     * @return 操作结果
     */
    @PostMapping("/force-leave")
    public Result<String> forceLeave(@RequestBody ForceLeaveRequest request) {
        log.info("管理员强制离场，记录编号: {}，备注: {}", request.getRecordNo(), request.getRemark());
        parkingRecordService.forceLeave(request.getRecordNo(), request.getRemark());
        return Result.success("强制离场成功");
    }
}

