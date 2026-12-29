package com.xifeng.fxh;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.xifeng.fxh.common.TraceContext;
import com.xifeng.fxh.config.SqlLoggingInterceptor;
import com.xifeng.fxh.config.TraceIdFilter;
import jakarta.servlet.ServletException;
import org.apache.ibatis.builder.StaticSqlSource;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalLoggingTest {
    @Test
    void requestLogsMetadataOnlyAndAlwaysCleansTrace() throws Exception {
        Logger logger = (Logger) LoggerFactory.getLogger(TraceIdFilter.class);
        ListAppender<ILoggingEvent> events = new ListAppender<>();
        events.start();
        logger.addAppender(events);
        try {
            var request = new MockHttpServletRequest("POST", "/api/fxh/v1/auth/login");
            request.setQueryString("password=secret-query");
            request.addHeader("jwt", "secret-token");
            request.setContent("secret-body".getBytes());
            var response = new MockHttpServletResponse();
            new TraceIdFilter().doFilter(request, response, (req, res) -> {
                assertThat(TraceContext.get()).isEqualTo(response.getHeader("X-Trace-Id"));
                ((jakarta.servlet.http.HttpServletResponse) res).setStatus(201);
            });
            assertThat(events.list.getFirst().getFormattedMessage())
                    .contains("method=POST", "status=201", "completed=true", "durationMs=")
                    .doesNotContain("secret-");
            assertThat(events.list.getFirst().getMDCPropertyMap().get("traceId"))
                    .isEqualTo(response.getHeader("X-Trace-Id"));
            assertThat(TraceContext.get()).isNull();
            assertThat(MDC.get("traceId")).isNull();
            assertThatThrownBy(() -> new TraceIdFilter().doFilter(
                    new MockHttpServletRequest("GET", "/failure"), new MockHttpServletResponse(),
                    (req, res) -> { throw new ServletException("test"); }))
                    .isInstanceOf(ServletException.class);
            assertThat(events.list.getLast().getFormattedMessage()).contains("completed=false");
            assertThat(TraceContext.get()).isNull();
            assertThat(MDC.get("traceId")).isNull();
        } finally {
            logger.detachAppender(events);
            events.stop();
        }
    }

    @Test
    void sqlLogsTemplateDurationAndFailureWithoutParameters() throws Throwable {
        Logger logger = (Logger) LoggerFactory.getLogger(SqlLoggingInterceptor.class);
        Level previous = logger.getLevel();
        ListAppender<ILoggingEvent> events = new ListAppender<>();
        events.start();
        logger.setLevel(Level.DEBUG);
        logger.addAppender(events);
        try {
            var configuration = new Configuration();
            var statement = new MappedStatement.Builder(configuration, "test.update",
                    new StaticSqlSource(configuration, "UPDATE sys_user SET password_hash = ? WHERE id = ?"),
                    SqlCommandType.UPDATE).build();
            Executor executor = mock(Executor.class);
            when(executor.update(any(), any())).thenReturn(1).thenThrow(new IllegalStateException("test"));
            var invocation = new Invocation(executor, Executor.class.getMethod("update", MappedStatement.class, Object.class),
                    new Object[]{statement, Map.of("password", "secret-password", "id", 1)});
            var interceptor = new SqlLoggingInterceptor();
            assertThat(interceptor.intercept(invocation)).isEqualTo(1);
            assertThat(events.list.getFirst().getFormattedMessage())
                    .contains("id=test.update", "password_hash = ?", "success=true", "durationMs=")
                    .doesNotContain("secret-password");
            assertThatThrownBy(() -> interceptor.intercept(invocation)).hasCauseInstanceOf(IllegalStateException.class);
            assertThat(events.list.getLast().getLevel()).isEqualTo(Level.WARN);
            assertThat(events.list.getLast().getFormattedMessage()).contains("success=false");
        } finally {
            logger.setLevel(previous);
            logger.detachAppender(events);
            events.stop();
        }
    }
}
