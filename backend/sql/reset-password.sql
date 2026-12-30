-- 已有库升级脚本，可重复执行；新库 init.sql 已包含该字段。
USE `fxh`;
SET @reset_version_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'token_version'
);
SET @reset_version_ddl = IF(@reset_version_exists = 0,
    'ALTER TABLE sys_user ADD COLUMN token_version BIGINT NOT NULL DEFAULT 0 COMMENT ''密码重置凭证版本''',
    'SELECT 1');
PREPARE reset_version_stmt FROM @reset_version_ddl;
EXECUTE reset_version_stmt;
DEALLOCATE PREPARE reset_version_stmt;
