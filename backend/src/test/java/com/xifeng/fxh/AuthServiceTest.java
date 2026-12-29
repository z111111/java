package com.xifeng.fxh;

import com.xifeng.fxh.common.ErrorCode;
import com.xifeng.fxh.dto.LoginRequest;
import com.xifeng.fxh.entity.SysUser;
import com.xifeng.fxh.entity.SysLoginLog;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import com.xifeng.fxh.exception.BizException;
import com.xifeng.fxh.mapper.SysLoginLogMapper;
import com.xifeng.fxh.mapper.SysUserMapper;
import com.xifeng.fxh.service.AuthService;
import com.xifeng.fxh.service.JwtTokenService;
import com.xifeng.fxh.vo.UserInfoVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private final SysUserMapper users = mock(SysUserMapper.class);
    private final SysLoginLogMapper logs = mock(SysLoginLogMapper.class);
    private final JwtTokenService tokens = mock(JwtTokenService.class);
    private final StringRedisTemplate redis = mock(StringRedisTemplate.class);
    @SuppressWarnings("unchecked")
    private final ValueOperations<String, String> values = mock(ValueOperations.class);
    private final AuthService service = new AuthService(users, logs, tokens, redis);
    private LoginRequest request;
    private SysUser user;

    @BeforeEach
    void setup() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new Configuration(), "test"), SysUser.class);
        request = new LoginRequest();
        request.setPhone("13800000000");
        request.setRole("terminal");
        request.setLoginType("password");
        request.setPassword("test-password");
        request.setAgreementAccepted(true);
        user = new SysUser();
        user.setId(1L);
        user.setRole("terminal");
        user.setStatus("active");
        user.setPasswordHash(new BCryptPasswordEncoder(4).encode(request.getPassword()));
        when(redis.opsForValue()).thenReturn(values);
        when(users.selectOne(any())).thenReturn(user);
    }

    @ParameterizedTest
    @ValueSource(strings = {"terminal", "promoter"})
    void successfulLoginReturnsSafeUserAndRecordsLogin(String role) {
        request.setRole(role);
        user.setRole(role);
        UserInfoVO info = new UserInfoVO();
        info.setPhone(request.getPhone());
        info.setRole(role);
        when(users.selectUserInfo(1L)).thenReturn(info);
        when(tokens.createToken(1L, role)).thenReturn("test-token");
        when(tokens.getExpireIn()).thenReturn(7200L);
        var result = service.login(request, "127.0.0.1", "test");
        assertEquals("test-token", result.getToken());
        assertEquals(7200L, result.getExpireIn());
        assertEquals("138****0000", result.getUser().getMaskedPhone());
        assertEquals(role, result.getUser().getRole());
        verify(users).update(isNull(), any());
        verify(logs).insert(argThat((SysLoginLog log) -> "success".equals(log.getResult())));
        verify(redis).delete("fxh:login:fail:13800000000");
    }

    @Test
    void agreementRequired() {
        request.setAgreementAccepted(false);
        fails(ErrorCode.AGREEMENT_REQUIRED);
        verifyNoInteractions(tokens);
    }

    @Test
    void disabledAccountRejected() {
        user.setStatus("disabled");
        fails(ErrorCode.ACCOUNT_DISABLED);
    }

    @Test
    void wrongRoleRejected() {
        request.setRole("promoter");
        fails(ErrorCode.ROLE_NOT_MATCH);
    }

    @Test
    void wrongPasswordRecorded() {
        request.setPassword("wrong");
        when(redis.execute(any(RedisScript.class), anyList())).thenReturn(1L);
        fails(ErrorCode.ACCOUNT_OR_PASSWORD_ERROR);
        verify(logs).insert(argThat((SysLoginLog log) -> "fail".equals(log.getResult())));
    }

    @Test
    void fifthFailureLocksAccount() {
        request.setPassword("wrong");
        when(redis.execute(any(RedisScript.class), anyList())).thenReturn(5L);
        fails(ErrorCode.TOO_FREQUENT);
    }

    @Test
    void lockedAccountCannotLoginWithCorrectPassword() {
        when(values.get(anyString())).thenReturn("5");
        fails(ErrorCode.TOO_FREQUENT);
        verifyNoInteractions(tokens);
    }

    @Test
    void missingCurrentUserIsUnauthorized() {
        assertEquals(ErrorCode.UNAUTHORIZED, assertThrows(BizException.class, () -> service.me(99L)).getErrorCode());
    }

    private void fails(ErrorCode expected) {
        assertEquals(expected, assertThrows(BizException.class,
                () -> service.login(request, "127.0.0.1", "test")).getErrorCode());
        verify(tokens, never()).createToken(anyLong(), anyString());
    }
}
