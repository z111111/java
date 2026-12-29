package com.xifeng.fxh.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结构：code / message / data / traceId/ timeStamp
 */
@Data
public class Result<T> implements Serializable {

    private int code;
    private String message;
    private T data;
    private String traceId;
    private Long timeStamp;

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        return build(ErrorCode.SUCCESS, data);
    }

    public static <T> Result<T> fail(ErrorCode errorCode) {
        return fail(errorCode, errorCode.getMessage());
    }

    public static <T> Result<T> fail(ErrorCode errorCode, String message) {
        return build(errorCode, null, message);
    }

    private static <T> Result<T> build(ErrorCode errorCode, T data) {
        return build(errorCode, data, errorCode.getMessage());
    }

    private static <T> Result<T> build(ErrorCode errorCode, T data, String message) {
        Result<T> result = new Result<>();
        result.setCode(errorCode.getCode());
        result.setMessage(message);
        result.setData(data);
        result.setTraceId(TraceContext.get());
        result.setTimeStamp(System.currentTimeMillis());
        return result;
    }
}
