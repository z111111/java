package com.xifeng.fxh;

import com.xifeng.fxh.entity.SysLoginLog;
import com.xifeng.fxh.mapper.SysLoginLogMapper;
import com.xifeng.fxh.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class AccountMapperIT {
    @Autowired JdbcTemplate jdbc;
    @Autowired SysUserMapper users;
    @Autowired SysLoginLogMapper logs;
    @Autowired SqlSessionTemplate sqlSession;

    @Test
    void accountQueriesAndLoginUpdatePreserveDeletionAndStatusRules() {
        String phone = "it-" + UUID.randomUUID().toString().substring(0, 12);
        jdbc.update("INSERT INTO sys_user (user_code, phone, password_hash, real_name, role, status) VALUES (?, ?, ?, ?, ?, ?)",
                phone, phone, "unchanged-hash", "XML test", "terminal", "active");
        var user = users.selectByPhone(phone);
        assertThat(user.getPasswordHash()).isEqualTo("unchanged-hash");
        assertThat(users.selectUserInfo(user.getId()).getUserCode()).isEqualTo(phone);
        LocalDateTime now = LocalDateTime.of(2026, 12, 29, 12, 0);
        assertThat(users.updateLoginInfo(user.getId(), now, "127.0.0.1")).isEqualTo(1);
        var updated = users.selectByPhone(phone);
        assertThat(updated.getLastLoginTime()).isEqualTo(now);
        assertThat(updated.getAgreeTime()).isEqualTo(now);
        assertThat(updated.getAgreementVersion()).isEqualTo("V1.0");
        assertThat(updated.getLastLoginIp()).isEqualTo("127.0.0.1");
        assertThat(updated.getPasswordHash()).isEqualTo("unchanged-hash");

        jdbc.update("UPDATE sys_user SET status = 'disabled' WHERE id = ?", user.getId());
        sqlSession.clearCache();
        assertThat(users.selectByPhone(phone)).isNotNull();
        assertThat(users.selectUserInfo(user.getId())).isNull();
        jdbc.update("UPDATE sys_user SET deleted = 1 WHERE id = ?", user.getId());
        sqlSession.clearCache();
        assertThat(users.selectByPhone(phone)).isNull();
        assertThat(users.selectUserInfo(user.getId())).isNull();
        assertThat(users.updateLoginInfo(user.getId(), now, "other")).isZero();
    }

    @Test
    void loginLogXmlSupportsFailedLoginWithoutUserAndGeneratedId() {
        var log = new SysLoginLog();
        log.setPhone("13800000000");
        log.setRole("terminal");
        log.setLoginType("password");
        log.setResult("fail");
        log.setFailReason("test");
        log.setLoginTime(LocalDateTime.now().withNano(0));
        assertThat(logs.insertLog(log)).isEqualTo(1);
        assertThat(log.getId()).isNotNull();
        assertThat(jdbc.queryForObject("SELECT result FROM sys_login_log WHERE id = ?", String.class, log.getId()))
                .isEqualTo("fail");
    }
}
