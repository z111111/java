package com.xifeng.fxh.controller;

import com.xifeng.fxh.common.ErrorCode;
import com.xifeng.fxh.common.Result;
import com.xifeng.fxh.dto.ResetPasswordRequest;
import com.xifeng.fxh.dto.SmsSendRequest;
import com.xifeng.fxh.exception.BizException;
import com.xifeng.fxh.service.PasswordResetService;
import com.xifeng.fxh.vo.SmsSendVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/fxh/v1/auth")
@Profile("dev & !prod")
@ConditionalOnProperty(name = "fxh.sms.local-enabled", havingValue = "true")
public class PasswordResetController {
    private static final Set<String> LOCAL = Set.of("127.0.0.1", "::1", "[::1]", "0:0:0:0:0:0:0:1", "localhost");
    private final PasswordResetService service;

    @PostMapping("/sms/send")
    public Result<SmsSendVO> send(@Valid @RequestBody SmsSendRequest body, HttpServletRequest request) {
        requireLocal(request);
        return Result.ok(service.sendLocalCode(body, request.getRemoteAddr()));
    }

    @PostMapping("/reset-password")
    public Result<Void> reset(@Valid @RequestBody ResetPasswordRequest body, HttpServletRequest request) {
        requireLocal(request);
        service.reset(body);
        return Result.ok();
    }

    private void requireLocal(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        String originHost = origin == null ? null : URI.create(origin).getHost();
        boolean localOrigin = origin == null || (originHost != null && LOCAL.contains(originHost));
        if (!LOCAL.contains(request.getRemoteAddr()) || !LOCAL.contains(request.getServerName()) || !localOrigin) {
            throw new BizException(ErrorCode.PARAM_INVALID, "本地验证码联调仅允许本机访问");
        }
    }
}
