package syx.user.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import syx.common.utils.Result;
import syx.common.utils.SecurityUtils;
import syx.user.dto.UserHomeDTO;
import syx.user.service.UserHomeService;

/**
 * 用户首页控制器
 * 处理用户首页相关接口
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/user/home")
@RequiredArgsConstructor
public class UserHomeController {
    
    private final UserHomeService userHomeService;
    
    /**
     * 获取用户首页数据
     * 包含用户基本信息和当前停车状态
     * 
     * @return 首页数据
     */
    @GetMapping
    public Result<UserHomeDTO> getHomeData() {
        String userId = SecurityUtils.getCurrentUserId();
        log.info("获取用户首页数据，用户ID：{}", userId);
        
        UserHomeDTO homeData = userHomeService.getUserHomeData(userId);
        return Result.success(homeData);
    }
}

