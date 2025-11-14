package syx.common.login.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import syx.common.login.dto.LoginRequest;
import syx.common.login.dto.LoginResponse;
import syx.common.login.dto.RegisterRequest;
import syx.common.login.service.LoginService;
import syx.common.utils.Result;

/**
 * 登录认证控制器
 * 处理用户登录、注册等认证相关接口
 * 
 * @author syx
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class LoginController {
    
    private final LoginService loginService;
    
    /**
     * 用户登录接口
     * 
     * @param request 登录请求
     * @return 登录响应（包含JWT令牌和用户信息）
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("用户登录请求，手机号：{}", request.getPhone());
        LoginResponse response = loginService.login(request);
        return Result.success("登录成功", response);
    }
    
    /**
     * 用户注册接口
     * 
     * @param request 注册请求
     * @return 登录响应（注册成功后自动登录）
     */
    @PostMapping("/register")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("用户注册请求，手机号：{}", request.getPhone());
        LoginResponse response = loginService.register(request);
        return Result.success("注册成功", response);
    }
    
    /**
     * 测试接口：验证JWT令牌是否有效
     * 需要携带有效的JWT令牌才能访问
     * 
     * @return 响应结果
     */
    @GetMapping("/test")
    public Result<String> test() {
        return Result.success("JWT令牌验证成功", "您已通过身份认证");
    }
}

