package com.xifeng.fxh.exception;

import com.xifeng.fxh.common.ErrorCode;
import lombok.Getter;

/**
 * 业务异常：携带契约错误码，由全局异常处理器统一转换
 */
@Getter
public class BizException extends RuntimeException {

    private final ErrorCode errorCode;

    public BizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BizException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
