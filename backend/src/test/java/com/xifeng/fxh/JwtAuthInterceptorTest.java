package com.xifeng.fxh;

import com.xifeng.fxh.interceptor.AuthContext;
import com.xifeng.fxh.service.JwtTokenService;
import com.xifeng.fxh.mapper.SysUserMapper;
import com.xifeng.fxh.vo.UserInfoVO;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.xifeng.fxh.entity.SysUser;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import java.time.Duration;
import com.xifeng.fxh.mapper.SysLoginLogMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import static org.mockito.Mockito.mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 骨架验收：无效 jwt 访问 /auth/me 返回 40102，且 ThreadLocal 已清理
 */
@SpringBootTest
@AutoConfigureMockMvc
class JwtAuthInterceptorTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenService jwtTokenService;

    @MockitoBean
    private SysUserMapper userMapper;

    @MockitoBean
    private SysLoginLogMapper logMapper;

    @MockitoBean
    private StringRedisTemplate redis;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void mockRedis() {
        when(redis.opsForValue()).thenReturn(mock(ValueOperations.class));
    }

    @Test
    void logoutRevokesTokenAndRejectsReuse() throws Exception {
        String token = jwtTokenService.createToken(1L, "terminal");
        mockMvc.perform(post("/api/fxh/v1/auth/logout").header("jwt", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0));
        verify(redis.opsForValue()).set(anyString(), eq("1"), any(Duration.class));
        when(redis.hasKey(anyString())).thenReturn(true);
        mockMvc.perform(get("/api/fxh/v1/auth/me").header("jwt", token))
                .andExpect(jsonPath("$.code").value(40102));
        assertNull(AuthContext.get());
    }

    @ParameterizedTest
    @ValueSource(strings = {"terminal", "promoter"})
    void passwordLoginAndCurrentUserFlow(String role) throws Exception {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setRole(role);
        user.setStatus("active");
        user.setPasswordHash(new BCryptPasswordEncoder(4).encode("test-password"));
        when(userMapper.selectOne(any())).thenReturn(user);
        UserInfoVO info = new UserInfoVO();
        info.setUserId(1L);
        info.setPhone("13800000000");
        info.setRole(role);
        when(userMapper.selectUserInfo(1L)).thenReturn(info);
        String body = mockMvc.perform(post("/api/fxh/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phone":"13800000000","loginType":"password","password":"test-password",
                                 "role":"%s","agreementAccepted":true}
                                """.formatted(role)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.user.role").value(role))
                .andExpect(jsonPath("$.data.user.passwordHash").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        String token = new ObjectMapper().readTree(body).path("data").path("token").asText();
        mockMvc.perform(get("/api/fxh/v1/auth/me").header("jwt", token))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.maskedPhone").value("138****0000"));
        assertNull(AuthContext.get());
    }

    @Test
    void malformedPhoneRejectedBeforeDatabaseAccess() throws Exception {
        mockMvc.perform(post("/api/fxh/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phone":"123","loginType":"password","password":"test",
                                 "role":"terminal","agreementAccepted":true}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(40002));
    }

    @Test
    void validPhonePassesValidation() throws Exception {
        mockMvc.perform(post("/api/fxh/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phone":"13800000000","loginType":"password","password":"test",
                                 "role":"terminal","agreementAccepted":true}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(40101));
    }

    @Test
    void invalidJwtReturns40102() throws Exception {
        mockMvc.perform(get("/api/fxh/v1/auth/me").header("jwt", "invalid.jwt.token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(40102))
                .andExpect(jsonPath("$.message").value("未登录或 jwt 失效"))
                .andExpect(jsonPath("$.traceId").isNotEmpty());
        assertNull(AuthContext.get());
    }

    @Test
    void missingJwtReturns40102() throws Exception {
        mockMvc.perform(get("/api/fxh/v1/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(40102))
                .andExpect(jsonPath("$.traceId").isNotEmpty());
        assertNull(AuthContext.get());
    }

    @Test
    void validJwtPassesAndClearsContext() throws Exception {
        UserInfoVO user = new UserInfoVO();
        user.setPhone("13800000000");
        user.setRole("terminal");
        when(userMapper.selectUserInfo(1L)).thenReturn(user);
        String token = jwtTokenService.createToken(1L, "terminal");
        mockMvc.perform(get("/api/fxh/v1/auth/me").header("jwt", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.traceId").isNotEmpty());
        assertNull(AuthContext.get());
    }
}
