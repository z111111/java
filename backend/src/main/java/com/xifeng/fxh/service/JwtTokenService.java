package com.xifeng.fxh.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/**
 * 自定义 jwt 请求头的基础签发与解析工具类（具体登录业务后续切片实现）
 */
@Slf4j
@Service
public class JwtTokenService {

    private final SecretKey secretKey;
    private final long expireIn;

    private final TokenBlacklistService tokenBlacklistService;

    public JwtTokenService(@Value("${fxh.jwt.secret:}") String secret,
                           @Value("${fxh.jwt.expire-in:7200}") long expireIn,
                           TokenBlacklistService tokenBlacklistService) {
        if (secret == null || secret.isBlank()) {
            log.warn("未配置 FXH_JWT_SECRET，本次启动使用临时密钥（重启后 token 失效，仅限开发环境）");
            this.secretKey = Jwts.SIG.HS256.key().build();
        } else {
            this.secretKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        }
        this.expireIn = expireIn;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    public long getExpireIn() {
        return expireIn;
    }

    /** 签发 jwt：subject 为 userId，附带 role 声明 */
    public String createToken(Long userId, String role) {
        return createToken(userId, role, 0L);
    }

    public String createToken(Long userId, String role, Long tokenVersion) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .claim("tokenVersion", tokenVersion)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expireIn * 1000))
                .signWith(secretKey)
                .compact();
    }

    /** 解析并校验签名与有效期，若已加入失效名单则抛出 IllegalArgumentException */
    public Claims parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        if (tokenBlacklistService.isRevoked(token)) {
            throw new IllegalArgumentException("token 已失效");
        }
        return claims;
    }

    /** 获取 token 剩余有效期（秒），供退出登录写入 Redis TTL */
    public long remainSeconds(Claims claims) {
        long remain = (claims.getExpiration().getTime() - System.currentTimeMillis()) / 1000;
        return Math.max(remain, 0);
    }

}
