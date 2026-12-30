package com.xifeng.fxh;

import com.xifeng.fxh.mapper.BannerMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import com.xifeng.fxh.service.JwtTokenService;
import com.xifeng.fxh.common.ErrorCode;
import com.xifeng.fxh.config.SqlLoggingInterceptor;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BannerIT {
    @Autowired JdbcTemplate jdbc;
    @Autowired BannerMapper mapper;
    @Autowired SqlSessionTemplate sqlSession;
    @Autowired MockMvc mvc;
    @Autowired JwtTokenService tokens;

    @Test
    void actualMybatisPlusQueryEmitsSqlTemplateLog() {
        Logger logger = (Logger) LoggerFactory.getLogger(SqlLoggingInterceptor.class);
        ListAppender<ILoggingEvent> events = new ListAppender<>();
        events.start();
        logger.addAppender(events);
        try {
            mapper.selectVisible();
            assertThat(events.list).anySatisfy(event -> assertThat(event.getFormattedMessage())
                    .contains("BannerMapper.selectVisible", "SELECT", "success=true", "durationMs="));
        } finally {
            logger.detachAppender(events);
            events.stop();
        }
    }

    @Test
    void filtersPublicationWindowStatusAndDeletionAndOrdersResults() {
        jdbc.update("UPDATE home_banner SET status = 'disabled'");
        add("second", "active", 2, 0, null, null);
        add("first", "active", 1, 0, null, null);
        add("same-order", "active", 2, 0, null, null);
        add("disabled", "disabled", 0, 0, null, null);
        add("deleted", "active", 0, 1, null, null);
        add("future", "active", 0, 0, "2999-01-01 00:00:00", null);
        add("expired", "active", 0, 0, null, "2000-01-01 00:00:00");
        assertThat(mapper.selectVisible()).extracting("title")
                .containsExactly("first", "second", "same-order");
        jdbc.update("UPDATE home_banner SET status = 'disabled'");
        // JDBC 更新不触发 MyBatis 清缓存，测试中显式清除同事务内的一级缓存。
        sqlSession.clearCache();
        assertThat(mapper.selectVisible()).isEmpty();
    }

    @Test
    void httpContractRequiresJwtAndReturnsDatabaseRecords() throws Exception {
        mvc.perform(get("/api/fxh/v1/banners"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(40102));
        jdbc.update("UPDATE home_banner SET status = 'disabled'");
        add("http-banner", "active", 0, 0, null, null);
        mvc.perform(get("/api/fxh/v1/banners").header("jwt", tokens.createToken(1L, "terminal")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(ErrorCode.SUCCESS.getCode()))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].title").value("http-banner"))
                .andExpect(jsonPath("$.data[0].imageUrl").value("/test.png"))
                .andExpect(jsonPath("$.timeStamp").isNumber());
    }

    private void add(String title, String status, int sort, int deleted, String start, String end) {
        jdbc.update("INSERT INTO home_banner (title, image_url, status, sort_order, deleted, start_time, end_time) VALUES (?, ?, ?, ?, ?, ?, ?)",
                title, "/test.png", status, sort, deleted, start, end);
    }
}
