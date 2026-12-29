package com.xifeng.fxh.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.xifeng.fxh.interceptor.AuthContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 公共字段自动填充：create_by / create_time / update_by / update_time
 */
@Component
public class MetaObjectHandlerImpl implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        String operator = currentUser();
        LocalDateTime now = LocalDateTime.now();
        this.strictInsertFill(metaObject, "createBy", String.class, operator);
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateBy", String.class, operator);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateBy", String.class, currentUser());
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }

    /** 登录上下文取当前用户 ID，未登录（如管理端导入）时记为 system */
    private String currentUser() {
        Long userId = AuthContext.getUserId();
        return userId == null ? "system" : String.valueOf(userId);
    }
}
