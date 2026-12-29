package com.xifeng.fxh.config;

import com.xifeng.fxh.common.TraceContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 请求入口生成 traceId，写入 MDC 与响应头，响应结束清理
 */
@Component
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String traceId = TraceContext.init();
        response.setHeader("X-Trace-Id", traceId);
        long started = System.nanoTime();
        boolean completed = false;
        try {
            filterChain.doFilter(request, response);
            completed = true;
        } finally {
            try {
                log.info("HTTP method={} path={} status={} completed={} durationMs={}",
                        request.getMethod(), request.getRequestURI().replace('\r', '_').replace('\n', '_'),
                        response.getStatus(), completed, (System.nanoTime() - started) / 1_000_000);
            } finally {
                TraceContext.clear();
            }
        }
    }
}
