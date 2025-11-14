package syx.common.exception;

import lombok.Getter;
import syx.common.utils.ResultCode;

/**
 * 业务异常类
 * 用于处理业务逻辑中的异常情况
 * 
 * @author syx
 */
@Getter
public class BusinessException extends RuntimeException {
    
    /**
     * 错误状态码
     */
    private final Integer code;
    
    /**
     * 错误消息
     */
    private final String message;
    
    /**
     * 构造方法（使用自定义消息）
     * 
     * @param message 错误消息
     */
    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.ERROR.getCode();
        this.message = message;
    }
    
    /**
     * 构造方法（使用状态码和消息）
     * 
     * @param code 状态码
     * @param message 错误消息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
    
    /**
     * 构造方法（使用ResultCode枚举）
     * 
     * @param resultCode 结果码枚举
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }
}

