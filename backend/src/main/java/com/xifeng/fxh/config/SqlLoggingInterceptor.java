package com.xifeng.fxh.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.stereotype.Component;

/** 统一记录 SQL 模板，不输出参数值或查询结果中的敏感信息。 */
@Slf4j
@Component
@Intercepts({
        @Signature(type = Executor.class, method = "query",
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(type = Executor.class, method = "query",
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class,
                        CacheKey.class, BoundSql.class}),
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
public class SqlLoggingInterceptor implements Interceptor {
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        MappedStatement statement = (MappedStatement) invocation.getArgs()[0];
        BoundSql boundSql = invocation.getArgs().length == 6 ? (BoundSql) invocation.getArgs()[5]
                : statement.getBoundSql(invocation.getArgs()[1]);
        String sql = boundSql.getSql().replaceAll("\\s+", " ").trim();
        long started = System.nanoTime();
        boolean success = false;
        try {
            Object result = invocation.proceed();
            success = true;
            return result;
        } finally {
            long duration = (System.nanoTime() - started) / 1_000_000;
            if (success) {
                log.debug("SQL id={} sql={} success=true durationMs={}", statement.getId(), sql, duration);
            } else {
                log.warn("SQL id={} sql={} success=false durationMs={}", statement.getId(), sql, duration);
            }
        }
    }
}
