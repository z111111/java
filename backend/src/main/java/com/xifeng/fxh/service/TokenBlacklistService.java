package com.xifeng.fxh.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * token 失效名单（Redis）：退出登录、修改密码时加入，TTL 取 token 剩余有效期
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private static final String KEY_PREFIX = "fxh:jwt:blacklist:";

    private final StringRedisTemplate stringRedisTemplate;

    /** 将 token 加入失效名单，ttlSeconds 为剩余有效期（秒） */
    public void revoke(String token, long ttlSeconds) {
        if (token == null || token.isBlank()) {
            return;
        }
        stringRedisTemplate.opsForValue().set(key(token), "1", Duration.ofSeconds(Math.max(ttlSeconds, 1)));
    }

    /** 判断 token 是否已失效；Redis 不可用时告警并放行，由签名校验兜底 */
    public boolean isRevoked(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key(token)));
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis 不可用，跳过 token 失效名单校验: {}", e.getMessage());
            return false;
        }
    }

    private String key(String token) {
        return KEY_PREFIX + DigestUtils.md5DigestAsHex(token.getBytes(StandardCharsets.UTF_8));
    }
}
