package com.xifeng.fxh.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xifeng.fxh.common.ErrorCode;
import com.xifeng.fxh.dto.LoginRequest;
import com.xifeng.fxh.entity.SysLoginLog;
import com.xifeng.fxh.entity.SysUser;
import com.xifeng.fxh.exception.BizException;
import com.xifeng.fxh.mapper.SysLoginLogMapper;
import com.xifeng.fxh.mapper.SysUserMapper;
import com.xifeng.fxh.vo.LoginVO;
import com.xifeng.fxh.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {
    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();
    private static final DefaultRedisScript<Long> RECORD_FAILURE = new DefaultRedisScript<>(
            "local n = redis.call('INCR', KEYS[1]); " +
            "if n == 1 or n == 5 then redis.call('EXPIRE', KEYS[1], 900) end; return n", Long.class);

    private final SysUserMapper userMapper;
    private final SysLoginLogMapper logMapper;
    private final JwtTokenService tokenService;
    private final StringRedisTemplate redis;

    public LoginVO login(LoginRequest request, String ip, String userAgent) {
        SysUser user = null;
        try {
            if (!Boolean.TRUE.equals(request.getAgreementAccepted())) {
                throw new BizException(ErrorCode.AGREEMENT_REQUIRED);
            }
            if (!"password".equals(request.getLoginType())) {
                throw new BizException(ErrorCode.PARAM_INVALID, "当前仅支持密码登录");
            }
            if (!List.of("terminal", "promoter").contains(request.getRole())
                    || request.getPassword() == null || request.getPassword().isBlank()
                    || request.getPassword().length() > 72) {
                throw new BizException(ErrorCode.PARAM_INVALID);
            }
            String key = "fxh:login:fail:" + request.getPhone();
            String failures = redis.opsForValue().get(key);
            if (failures != null && Long.parseLong(failures) >= 5) {
                throw new BizException(ErrorCode.TOO_FREQUENT);
            }
            user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getPhone, request.getPhone()));
            if (user != null && !"active".equals(user.getStatus())) {
                throw new BizException(ErrorCode.ACCOUNT_DISABLED);
            }
            if (user != null && !request.getRole().equals(user.getRole())) {
                throw new BizException(ErrorCode.ROLE_NOT_MATCH);
            }
            if (user == null || user.getPasswordHash() == null
                    || !PASSWORD_ENCODER.matches(request.getPassword(), user.getPasswordHash())) {
                Long count = redis.execute(RECORD_FAILURE, List.of(key));
                throw new BizException(count != null && count >= 5
                        ? ErrorCode.TOO_FREQUENT : ErrorCode.ACCOUNT_OR_PASSWORD_ERROR);
            }
            LocalDateTime now = LocalDateTime.now();
            userMapper.update(null, Wrappers.<SysUser>lambdaUpdate().eq(SysUser::getId, user.getId())
                    .set(SysUser::getLastLoginTime, now).set(SysUser::getLastLoginIp, ip)
                    .set(SysUser::getAgreementVersion, "V1.0").set(SysUser::getAgreeTime, now));
            UserInfoVO info = me(user.getId());
            LoginVO result = new LoginVO();
            result.setToken(tokenService.createToken(user.getId(), user.getRole()));
            result.setExpireIn(tokenService.getExpireIn());
            result.setUser(info);
            record(request, user, ip, userAgent, null);
            redis.delete(key);
            return result;
        } catch (BizException exception) {
            record(request, user, ip, userAgent, exception.getErrorCode());
            throw exception;
        }
    }

    public UserInfoVO me(Long userId) {
        UserInfoVO info = userId == null ? null : userMapper.selectUserInfo(userId);
        if (info == null) throw new BizException(ErrorCode.UNAUTHORIZED);
        info.setMaskedPhone(info.getPhone().substring(0, 3) + "****" + info.getPhone().substring(7));
        info.setRoleName("terminal".equals(info.getRole()) ? "终端门店" : "促销员");
        return info;
    }

    private void record(LoginRequest request, SysUser user, String ip, String userAgent, ErrorCode error) {
        SysLoginLog log = new SysLoginLog();
        log.setUserId(user == null ? null : user.getId());
        log.setPhone(request.getPhone());
        log.setRole(request.getRole());
        log.setLoginType(request.getLoginType());
        log.setIp(ip);
        log.setUserAgent(userAgent == null ? null : userAgent.substring(0, Math.min(userAgent.length(), 255)));
        log.setResult(error == null ? "success" : "fail");
        log.setFailReason(error == null ? null : error.getMessage());
        log.setLoginTime(LocalDateTime.now());
        logMapper.insert(log);
    }
}
