package com.xifeng.fxh.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import com.xifeng.fxh.common.ErrorCode;
import com.xifeng.fxh.exception.BizException;

/**
 * 短信限流基础工具（Redis）：同手机号同场景 60s 冷却、1 小时最多 5 条、验证码 5 分钟有效
 * 具体发送与校验逻辑在切片 1 业务实现阶段接入
 */
@Service
@RequiredArgsConstructor
public class SmsRateLimiter {

    /** 短信冷却时间（秒） */
    public static final long COOLDOWN_SECONDS = 60;
    /** 单手机号单场景 1 小时最多发送条数 */
    public static final long MAX_PER_HOUR = 5;
    /** 验证码有效期（秒） */
    public static final long CODE_EXPIRE_SECONDS = 300;

    private static final String COOLDOWN_PREFIX = "fxh:sms:cooldown:";
    private static final String HOUR_LIMIT_PREFIX = "fxh:sms:hour:";

    private final StringRedisTemplate stringRedisTemplate;

    private static final DefaultRedisScript<Long> RESERVE = new DefaultRedisScript<>("""
            if redis.call('EXISTS', KEYS[1]) == 1 then return 0 end
            if tonumber(redis.call('GET', KEYS[2]) or '0') >= 5 then return 0 end
            if tonumber(redis.call('GET', KEYS[3]) or '0') >= 20 then return 0 end
            redis.call('SET', KEYS[1], '1', 'EX', 60)
            if redis.call('INCR', KEYS[2]) == 1 then redis.call('EXPIRE', KEYS[2], 3600) end
            if redis.call('INCR', KEYS[3]) == 1 then redis.call('EXPIRE', KEYS[3], 3600) end
            return 1
            """, Long.class);
    private static final DefaultRedisScript<Long> ATTEMPT = new DefaultRedisScript<>("""
            local n = redis.call('INCR', KEYS[1])
            if n == 1 then redis.call('EXPIRE', KEYS[1], 300) end
            return n
            """, Long.class);

    public void reserveSend(String phone, String scene, String ip) {
        Long allowed = stringRedisTemplate.execute(RESERVE, List.of(
                key(COOLDOWN_PREFIX, phone, scene), key(HOUR_LIMIT_PREFIX, phone, scene),
                "fxh:sms:ip:" + ip));
        if (!Long.valueOf(1).equals(allowed)) throw new BizException(ErrorCode.TOO_FREQUENT);
    }

    public void recordVerification(Long codeId) {
        Long count = stringRedisTemplate.execute(ATTEMPT, List.of("fxh:sms:verify:" + codeId));
        if (count == null || count > 5) throw new BizException(ErrorCode.TOO_FREQUENT);
    }

    /** 读取剩余冷却秒数，0 表示可发送 */
    public long remainingCooldown(String phone, String scene) {
        Long ttl = stringRedisTemplate.getExpire(key(COOLDOWN_PREFIX, phone, scene));
        return ttl == null || ttl <= 0 ? 0 : ttl;
    }

    /** 发送成功后记录冷却与小时计数，返回本小时累计发送条数 */
    public long recordSend(String phone, String scene) {
        stringRedisTemplate.opsForValue().set(key(COOLDOWN_PREFIX, phone, scene), "1",
                Duration.ofSeconds(COOLDOWN_SECONDS));
        String hourKey = key(HOUR_LIMIT_PREFIX, phone, scene);
        Long count = stringRedisTemplate.opsForValue().increment(hourKey);
        if (count != null && count == 1) {
            stringRedisTemplate.expire(hourKey, Duration.ofHours(1));
        }
        return count == null ? 0 : count;
    }

    /** 清除冷却（业务异常时回滚计数用） */
    public void clearCooldown(String phone, String scene) {
        stringRedisTemplate.delete(key(COOLDOWN_PREFIX, phone, scene));
    }

    private String key(String prefix, String phone, String scene) {
        return prefix + scene + ":" + phone;
    }
}
