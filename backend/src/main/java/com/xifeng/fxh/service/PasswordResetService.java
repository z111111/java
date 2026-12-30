package com.xifeng.fxh.service;

import com.xifeng.fxh.common.ErrorCode;
import com.xifeng.fxh.dto.ResetPasswordRequest;
import com.xifeng.fxh.dto.SmsSendRequest;
import com.xifeng.fxh.entity.SysSmsCode;
import com.xifeng.fxh.entity.SysUser;
import com.xifeng.fxh.exception.BizException;
import com.xifeng.fxh.mapper.SysSmsCodeMapper;
import com.xifeng.fxh.mapper.SysUserMapper;
import com.xifeng.fxh.vo.SmsSendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PasswordResetService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
    private final SysUserMapper users;
    private final SysSmsCodeMapper codes;
    private final SmsRateLimiter limiter;
    private final StringRedisTemplate redis;

    @Transactional
    public SmsSendVO sendLocalCode(SmsSendRequest request, String ip) {
        if (!"reset_pwd".equals(request.getScene())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "当前仅支持找回密码验证码");
        }
        requireAccount(request.getPhone(), request.getRole());
        limiter.reserveSend(request.getPhone(), request.getScene(), ip);
        String value = String.format("%06d", RANDOM.nextInt(1_000_000));
        SysSmsCode code = new SysSmsCode();
        code.setPhone(request.getPhone());
        code.setScene("reset_pwd");
        code.setCodeHash(ENCODER.encode(value));
        code.setExpireTime(LocalDateTime.now().plusSeconds(SmsRateLimiter.CODE_EXPIRE_SECONDS));
        code.setSendIp(ip);
        codes.insertCode(code);
        SmsSendVO result = new SmsSendVO();
        result.setCooldown(SmsRateLimiter.COOLDOWN_SECONDS);
        result.setExpireIn(SmsRateLimiter.CODE_EXPIRE_SECONDS);
        result.setDevCode(value);
        return result;
    }

    @Transactional
    public void reset(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "两次输入的密码不一致");
        }
        SysUser user = requireAccount(request.getPhone(), request.getRole());
        SysSmsCode code = codes.selectLatestForUpdate(request.getPhone(), "reset_pwd");
        if (code == null || Integer.valueOf(1).equals(code.getUsed())
                || !code.getExpireTime().isAfter(LocalDateTime.now())) {
            throw new BizException(ErrorCode.SMS_CODE_EXPIRED);
        }
        limiter.recordVerification(code.getId());
        if (!ENCODER.matches(request.getSmsCode(), code.getCodeHash())) {
            throw new BizException(ErrorCode.SMS_CODE_ERROR);
        }
        if (codes.consume(code.getId()) != 1) throw new BizException(ErrorCode.SMS_CODE_EXPIRED);
        if (users.resetPassword(user.getId(), ENCODER.encode(request.getNewPassword())) != 1) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED);
        }
        redis.delete("fxh:login:fail:" + request.getPhone());
    }

    private SysUser requireAccount(String phone, String role) {
        // 与发送、重置共用同一用户行锁，避免并发发送和验证码重放。
        SysUser user = users.selectForPasswordReset(phone);
        if (user == null || !"active".equals(user.getStatus()) || !role.equals(user.getRole())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "账号不存在、不可用或角色不匹配");
        }
        return user;
    }
}
