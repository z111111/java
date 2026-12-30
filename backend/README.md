# 本地数据库

## 全局日志

控制台和 `logs/fxh-server.log` 统一携带 traceId，可通过响应头 `X-Trace-Id` 关联请求。
请求日志记录方法、路径、HTTP 状态、是否正常完成及耗时；业务错误码及系统异常由全局异常处理器记录。
SQL 日志全局记录 Mapper 方法、占位符 SQL 模板、成功状态及耗时，不打印绑定参数和查询结果。
请求头、查询参数及请求/响应体不进入访问日志，避免记录密码、验证码和 JWT。

文件按天或达到 10MB 滚动，保留 14 天，归档总量上限 1GB。
可通过 `FXH_LOG_FILE` 指定文件位置；相对路径以服务启动目录为基准。
SQL 模板日志级别由 `logging.level.com.xifeng.fxh.config.SqlLoggingInterceptor` 控制，默认 DEBUG。

开发环境默认连接 MySQL：127.0.0.1:3306/fxh，用户名 root。
可通过 FXH_DB_URL、FXH_DB_USERNAME、FXH_DB_PASSWORD 覆盖，密码不要提交到源码。

## 初始化

在 backend 目录打开 PowerShell，运行以下命令并在本机提示中输入 MySQL 密码：

```powershell
& 'C:/Program Files/MySQL/MySQL Server 8.4/bin/mysql.exe' --host=127.0.0.1 --port=3306 --user=root --password --default-character-set=utf8mb4
```

进入 MySQL 后执行：

```sql
SOURCE E:/项目/app2/backend/sql/init.sql;
SELECT DATABASE();
SHOW TABLES;
SELECT COUNT(*) AS user_count FROM sys_user WHERE deleted = 0;
```

init.sql 仅通过 IF NOT EXISTS 创建数据库及 6 张表，不删除已有数据，不创建登录账号。
已有表的字段结构不会自动更新。
忘记密码功能的已有库需另外执行 `sql/reset-password.sql`，使用与接口说明见 [PASSWORD-RESET-API.md](PASSWORD-RESET-API.md)。

## 启动

IDEA：Run → Edit Configurations → FxhApplication → Environment variables，
配置 FXH_DB_PASSWORD 为本机数据库密码，然后重新启动后端。
也可在已配置 FXH_DB_PASSWORD 的终端执行 mvn spring-boot:run。

Redis 默认使用 127.0.0.1:6379，密码登录限流依赖 Redis。
登录账号须由管理端创建，sys_user.status 为 active，password_hash 为 BCrypt 哈希；
仅创建空表后仍不能使用原型账号登录。

## 本地默认测试账号

手动执行 `sql/dev-account.sql` 可创建终端测试账号（不会覆盖已有同手机号账号）：

- 角色：终端登录
- 手机号：13800000000
- 密码：Fxh@123456

仅用于本地联调，应用启动不会自动创建该账号。
