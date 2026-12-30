package com.xifeng.fxh.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xifeng.fxh.common.ErrorCode;
import com.xifeng.fxh.common.Result;
import com.xifeng.fxh.service.JwtTokenService;
import com.xifeng.fxh.mapper.SysUserMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 自定义 jwt 请求头拦截器：放行登录与发短信，其余校验 token 并写入 ThreadLocal
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtTokenService jwtTokenService;
    private final ObjectMapper objectMapper;
    private final SysUserMapper users;

    @Value("${fxh.jwt.header:jwt}")
    private String jwtHeader;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        String token = request.getHeader(jwtHeader);
        if (token == null || token.isBlank()) {
            log.warn("缺少 {} 请求头: {}", jwtHeader, request.getRequestURI());
            return reject(response);
        }
        try {
            Claims claims = jwtTokenService.parse(token);
            Long userId = Long.valueOf(claims.getSubject());
            String role = claims.get("role", String.class);
            if (role == null || role.isBlank()) {
                return reject(response);
            }
            Long currentVersion = users.selectTokenVersion(userId);
            Number tokenVersion = claims.get("tokenVersion", Number.class);
            long version = tokenVersion == null ? 0 : tokenVersion.longValue();
            if (currentVersion == null || currentVersion != version) {
                return reject(response);
            }
            AuthContext.set(userId, role, token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("jwt 校验失败 type={}", e.getClass().getSimpleName());
            return reject(response);
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        AuthContext.clear();
    }

    /** 统一返回 40102，HTTP 状态保持 200 以遵循契约响应结构 */
    private boolean reject(HttpServletResponse response) throws IOException {
        AuthContext.clear();
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(ErrorCode.UNAUTHORIZED)));
        return false;
    }
}
