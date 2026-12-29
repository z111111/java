package com.xifeng.fxh.controller;

import com.xifeng.fxh.common.Result;
import com.xifeng.fxh.dto.LoginRequest;
import com.xifeng.fxh.interceptor.AuthContext;
import com.xifeng.fxh.service.AuthService;
import com.xifeng.fxh.service.JwtTokenService;
import com.xifeng.fxh.service.TokenBlacklistService;
import com.xifeng.fxh.vo.LoginVO;
import com.xifeng.fxh.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 密码登录与当前用户查询
 * 无效 / 缺失 jwt 由 JwtAuthInterceptor 统一返回 40102
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/fxh/v1/auth")
public class AuthController {
    private final AuthService authService;
    private final JwtTokenService tokenService;
    private final TokenBlacklistService tokenBlacklistService;

    @PostMapping("/logout")
    public Result<Void> logout() {
        String token = AuthContext.get().getToken();
        tokenBlacklistService.revoke(token, tokenService.remainSeconds(tokenService.parse(token)));
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        return Result.ok(authService.login(body, request.getRemoteAddr(), request.getHeader("User-Agent")));
    }

    @GetMapping("/me")
    public Result<UserInfoVO> me() {
        return Result.ok(authService.me(AuthContext.getUserId()));
    }
}
