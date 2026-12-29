package com.xifeng.fxh.common;

import org.slf4j.MDC;

import java.util.UUID;

/**
 * 链路追踪上下文：生成 traceId 并写入 MDC 日志，响应结束后清理
 */
public final class TraceContext {

    private static final ThreadLocal<String> TRACE_ID = new ThreadLocal<>();

    private TraceContext() {
    }

    /** 生成并绑定 16 位十六进制 traceId，与契约示例格式一致 */
    public static String init() {
        String traceId = UUID.randomUUID().toString().replace("-", "");
        TRACE_ID.set(traceId);
        MDC.put("traceId", traceId);
        return traceId;
    }

    public static String get() {
        return TRACE_ID.get();
    }

    public static void clear() {
        TRACE_ID.remove();
        MDC.remove("traceId");
    }
}
