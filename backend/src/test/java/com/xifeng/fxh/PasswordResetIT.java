package com.xifeng.fxh;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xifeng.fxh.common.ErrorCode;
import com.xifeng.fxh.service.JwtTokenService;
import com.xifeng.fxh.service.SmsRateLimiter;
import com.xifeng.fxh.exception.BizException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.mybatis.spring.SqlSessionTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PasswordResetIT {
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JwtTokenService tokens;
    @Autowired SmsRateLimiter limiter;
    @Autowired StringRedisTemplate redis;
    @Autowired SqlSessionTemplate sqlSession;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final List<String> redisKeys = new ArrayList<>();
    private String phone;
    private long userId;
    private int localCodesSent;
    private String role = "terminal";

    @BeforeEach
    void account() {
        phone = "199" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        jdbc.update("INSERT INTO sys_user (user_code, phone, password_hash, real_name, role, status) VALUES (?, ?, ?, ?, ?, ?)",
                "reset-" + phone, phone, encoder.encode("OldPass@123"), "reset test", "terminal", "active");
        userId = jdbc.queryForObject("SELECT id FROM sys_user WHERE phone = ?", Long.class, phone);
        redisKeys.add("fxh:sms:cooldown:reset_pwd:" + phone);
        redisKeys.add("fxh:sms:hour:reset_pwd:" + phone);
        redisKeys.add("fxh:login:fail:" + phone);
    }

    @AfterEach
    void cleanRedis() {
        redis.delete(redisKeys);
        for (int i = 0; i < localCodesSent; i++) redis.opsForValue().decrement("fxh:sms:ip:127.0.0.1");
    }

    @ParameterizedTest
    @ValueSource(strings = {"terminal", "promoter"})
    void resetIsOneTimeChangesPasswordAndRejectsOldSession(String selectedRole) throws Exception {
        role = selectedRole;
        jdbc.update("UPDATE sys_user SET role = ? WHERE id = ?", role, userId);
        String oldToken = tokens.createToken(userId, role);
        redis.opsForValue().set("fxh:login:fail:" + phone, "5", java.time.Duration.ofMinutes(15));
        assertCode(call(get("/api/fxh/v1/auth/me").header("jwt", oldToken)), ErrorCode.SUCCESS);
        JsonNode sent = send();
        assertCode(sent, ErrorCode.SUCCESS);
        String code = sent.at("/data/devCode").asText();
        assertThat(code).matches("[0-9]{6}");
        assertThat(sent.at("/data/cooldown").asInt()).isEqualTo(60);
        String stored = jdbc.queryForObject("SELECT code_hash FROM sys_sms_code WHERE phone = ? ORDER BY id DESC LIMIT 1", String.class, phone);
        assertThat(stored).isNotEqualTo(code);
        assertThat(encoder.matches(code, stored)).isTrue();
        assertCode(send(), ErrorCode.TOO_FREQUENT);
        assertCode(reset(code.equals("000000") ? "000001" : "000000", "NewPass@123", "NewPass@123"), ErrorCode.SMS_CODE_ERROR);
        assertCode(reset(code, "NewPass@123", "different"), ErrorCode.PARAM_INVALID);
        assertCode(reset(code, "NewPass@123", "NewPass@123"), ErrorCode.SUCCESS);
        assertThat(encoder.matches("NewPass@123", jdbc.queryForObject("SELECT password_hash FROM sys_user WHERE id = ?", String.class, userId))).isTrue();
        assertThat(jdbc.queryForObject("SELECT token_version FROM sys_user WHERE id = ?", Long.class, userId)).isEqualTo(1L);
        assertThat(redis.hasKey("fxh:login:fail:" + phone)).isFalse();
        assertCode(call(get("/api/fxh/v1/auth/me").header("jwt", oldToken)), ErrorCode.UNAUTHORIZED);
        assertCode(login("OldPass@123"), ErrorCode.ACCOUNT_OR_PASSWORD_ERROR);
        JsonNode loggedIn = login("NewPass@123");
        assertCode(loggedIn, ErrorCode.SUCCESS);
        assertCode(call(get("/api/fxh/v1/auth/me").header("jwt", loggedIn.at("/data/token").asText())), ErrorCode.SUCCESS);
        assertCode(reset(code, "OtherPass@123", "OtherPass@123"), ErrorCode.SMS_CODE_EXPIRED);
    }

    @Test
    void rejectsExpiredCodeAndRemoteOrCrossOriginLocalCodeRequests() throws Exception {
        JsonNode sent = send();
        String code = sent.at("/data/devCode").asText();
        assertCode(sent, ErrorCode.SUCCESS);
        jdbc.update("UPDATE sys_sms_code SET expire_time = '2000-01-01 00:00:00' WHERE phone = ?", phone);
        assertCode(reset(code, "NewPass@123", "NewPass@123"), ErrorCode.SMS_CODE_EXPIRED);
        assertCode(call(sms().with(request -> { request.setRemoteAddr("192.0.2.1"); return request; })), ErrorCode.PARAM_INVALID);
        assertCode(call(sms().header("Origin", "https://example.com")), ErrorCode.PARAM_INVALID);
        assertCode(call(sms().header("Origin", "null")), ErrorCode.PARAM_INVALID);
        assertCode(call(post("/api/fxh/v1/auth/reset-password").contentType("application/json")
                .content(json.writeValueAsString(Map.of("phone", phone, "role", "terminal", "smsCode", "123456",
                        "newPassword", "weak", "confirmPassword", "weak")))), ErrorCode.PARAM_INVALID);
    }

    @Test
    void limitsVerificationAttemptsAndSendCountUsingRedis() {
        long codeId = -ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
        redisKeys.add("fxh:sms:verify:" + codeId);
        for (int i = 0; i < 5; i++) limiter.recordVerification(codeId);
        assertThatThrownBy(() -> limiter.recordVerification(codeId)).isInstanceOf(BizException.class);
        String ip = "test-" + UUID.randomUUID();
        redisKeys.add("fxh:sms:ip:" + ip);
        for (int i = 0; i < 5; i++) {
            limiter.reserveSend(phone, "reset_pwd", ip);
            redis.delete("fxh:sms:cooldown:reset_pwd:" + phone);
        }
        assertThatThrownBy(() -> limiter.reserveSend(phone, "reset_pwd", ip)).isInstanceOf(BizException.class);
    }

    @Test
    void rejectsWrongRoleAndDisabledAccounts() throws Exception {
        role = "promoter";
        assertCode(send(), ErrorCode.PARAM_INVALID);
        role = "terminal";
        jdbc.update("UPDATE sys_user SET status = 'disabled' WHERE id = ?", userId);
        // 清除测试事务中 JDBC 更新之前的 MyBatis 一级缓存。
        sqlSession.clearCache();
        assertCode(send(), ErrorCode.PARAM_INVALID);
    }

    private MockHttpServletRequestBuilder sms() throws Exception {
        return post("/api/fxh/v1/auth/sms/send").contentType("application/json")
                .content(json.writeValueAsString(Map.of("phone", phone, "scene", "reset_pwd", "role", role)));
    }

    private JsonNode send() throws Exception {
        JsonNode sent = call(sms());
        if (sent.path("code").asInt() == ErrorCode.SUCCESS.getCode()) localCodesSent++;
        Long codeId = jdbc.queryForObject("SELECT MAX(id) FROM sys_sms_code WHERE phone = ?", Long.class, phone);
        if (codeId != null) redisKeys.add("fxh:sms:verify:" + codeId);
        return sent;
    }

    private JsonNode reset(String code, String password, String confirm) throws Exception {
        return call(post("/api/fxh/v1/auth/reset-password").contentType("application/json").content(json.writeValueAsString(
                Map.of("phone", phone, "role", role, "smsCode", code, "newPassword", password, "confirmPassword", confirm))));
    }

    private JsonNode login(String password) throws Exception {
        return call(post("/api/fxh/v1/auth/login").contentType("application/json").content(json.writeValueAsString(
                Map.of("phone", phone, "role", role, "loginType", "password", "password", password, "agreementAccepted", true))));
    }

    private JsonNode call(MockHttpServletRequestBuilder request) throws Exception {
        return json.readTree(mvc.perform(request).andReturn().getResponse().getContentAsString());
    }

    private void assertCode(JsonNode result, ErrorCode expected) {
        assertThat(result.path("code").asInt()).isEqualTo(expected.getCode());
    }
}
