package com.xifeng.fxh.interceptor;

import lombok.Getter;

/**
 * 登录上下文：拦截器解析 jwt 后写入 userId / role，请求结束必须清理
 */
public final class AuthContext {

    private static final ThreadLocal<AuthUser> CONTEXT = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(Long userId, String role, String token) {
        CONTEXT.set(new AuthUser(userId, role, token));
    }

    public static AuthUser get() {
        return CONTEXT.get();
    }

    public static Long getUserId() {
        AuthUser user = CONTEXT.get();
        return user == null ? null : user.getUserId();
    }

    public static String getRole() {
        AuthUser user = CONTEXT.get();
        return user == null ? null : user.getRole();
    }

    public static String getToken() {
        AuthUser user = CONTEXT.get();
        return user == null ? null : user.getToken();
    }

    public static void clear() {
        CONTEXT.remove();
    }

    @Getter
    public static class AuthUser {
        private final Long userId;
        private final String role;
        private final String token;

        public AuthUser(Long userId, String role, String token) {
            this.userId = userId;
            this.role = role;
            this.token = token;
        }
    }
}
