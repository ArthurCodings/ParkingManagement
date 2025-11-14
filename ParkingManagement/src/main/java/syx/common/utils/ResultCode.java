package syx.common.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 * 
 * @author syx
 */
@Getter
@AllArgsConstructor
public enum ResultCode {
    
    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),
    
    /**
     * 失败
     */
    ERROR(500, "操作失败"),
    
    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),
    
    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权，请先登录"),
    
    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),
    
    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),
    
    /**
     * 用户不存在
     */
    USER_NOT_EXIST(1001, "用户不存在"),
    
    /**
     * 手机号已存在
     */
    PHONE_EXIST(1002, "手机号已被注册"),
    
    /**
     * 邮箱已存在
     */
    EMAIL_EXIST(1003, "邮箱已被使用"),
    
    /**
     * 密码错误
     */
    PASSWORD_ERROR(1004, "密码错误"),
    
    /**
     * 账户已被冻结
     */
    ACCOUNT_FROZEN(1005, "账户已被冻结，请联系管理员"),
    
    /**
     * 两次密码不一致
     */
    PASSWORD_NOT_MATCH(1006, "两次输入的密码不一致"),
    
    /**
     * Token无效
     */
    TOKEN_INVALID(2001, "Token无效"),
    
    /**
     * Token过期
     */
    TOKEN_EXPIRED(2002, "Token已过期，请重新登录");
    
    /**
     * 状态码
     */
    private final Integer code;
    
    /**
     * 消息
     */
    private final String message;
}

