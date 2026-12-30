# 忘记密码（本地验证码联调）

## 使用

已有数据库先执行 `sql/reset-password.sql`，为 sys_user 添加默认值为 0 的 token_version，脚本可重复执行。本机已执行；新数据库的 init.sql 已包含该字段。

启动 MySQL、Redis、后端与前端，在登录页点击“忘记密码？”，选择账号角色并输入已绑定手机号。获取验证码后，页面显示本地验证码，输入验证码与两次新密码，提交成功后返回登录页。

密码为 8～20 位可打印 ASCII 字符，必须包含大小写字母、数字与特殊字符，不允许空格。重置后旧密码不可用，所有重置前的 JWT 都会失效，原登录失败锁定计数清除；再次登录获得新凭证。不会自动登录。

当前按用户确认只实现本地联调，不发送真实短信。本地验证码不写入日志、不以明文落库，不使用固定万能码。

## 接口

沿用统一 Result，当前成功码为 200，前端兼容既有 0。以下接口无需 JWT。

`POST /api/fxh/v1/auth/sms/send`

```json
{"phone":"13800000000","role":"terminal","scene":"reset_pwd"}
```

成功的 data 为 `{"cooldown":60,"expireIn":300,"devCode":"随机6位数字"}`。role 支持 terminal/promoter，当前只支持 reset_pwd 场景。

`POST /api/fxh/v1/auth/reset-password`

```json
{"phone":"13800000000","role":"terminal","smsCode":"获取到的6位验证码","newPassword":"Example@123","confirmPassword":"Example@123"}
```

成功 data 为 null。错误码沿用 40001/40002（参数）、40103（验证码错误）、40104（验证码过期或已使用）、42901（限流）。账号不存在、角色不匹配、账号停用统一返回 40001。

## 运行边界

接口仅在 dev 且非 prod profile、`fxh.sms.local-enabled=true` 时注册，dev 配置通过 `FXH_LOCAL_SMS_ENABLED` 控制。关闭开关或生产 profile 不注册接口。请求来源 IP、Host 和 Origin 必须属于本机，不能用于远程或生产短信验证。真实短信发送留待提供平台契约后接入。

同手机号每 60 秒最多发送一次、每小时最多 5 次，同 IP 每小时最多 20 次。Redis 使用原子脚本预占额度；发送后数据库失败时额度保守保留。验证码 5 分钟有效，只接受最新验证码，每条最多校验 5 次。失败次数不会随数据库事务回滚而清除。

用户行与验证码行加锁；消费验证码、BCrypt 更新密码、递增 token_version 在同一数据库事务内提交。每个受保护请求检查数据库中的凭证版本，数据库不可用时不会放行。

## 验证

后端：`mvn -Dtest=PasswordResetAvailabilityTest,PasswordResetIT,GlobalLoggingTest,AccountMapperIT,BannerIT test`，需要本地 MySQL、Redis，测试账户、密码与验证码写入均由事务回滚。

前端：`npm test`、`npm run build`。Playwright 验证登录入口、验证码展示、表单提交和返回登录；真实短信未接入。
