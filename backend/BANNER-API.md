# 首页轮播图

## 范围与接口

当前首页为 Vue2 H5，不是原生小程序。复用 Vant Swipe、统一 request 与 JWT；此次只实现截图顶部轮播区域，不实现会员卡等首页其他区域，也不新增管理后台或图片上传。

`GET /api/fxh/v1/banners`，无参数，必须携带现有 `jwt` 请求头。

```json
{"code":0,"message":"成功","data":[{"id":1,"title":"悠悠夏长，慢品凤香","imageUrl":"/banners/summer.jpg"}],"traceId":"...","timeStamp":1798500000000}
```

无数据返回 `data: []`；未登录沿用 `40102`；服务异常沿用全局错误处理。只返回 active、deleted=0 且开始时间 <= 数据库当前时间 < 结束时间的记录；任一时间为空表示该端不限。按 sort_order、id 升序。数据库与运营排期使用同一时区。

## 数据部署

新库先执行 sql/init.sql，再执行 sql/banner.sql；已有库只需执行 sql/banner.sql。脚本不自动发布图片，也不覆盖已有数据。

本地展示可继续执行 `sql/banner-data.sql`，添加四张官网产品图，分别为红西凤、珍藏版、七彩西凤和酒海陈藏系列，排序为 10/20/30/40，状态 active。脚本按图片路径检查是否已存在，重复执行不重复添加，也不覆盖已配置的记录。图片已保存至前端 `public/banners/`，来源见该目录 SOURCES.md。

运营图片放在前端 public/banners/ 下，或使用可访问的 HTTPS 图片地址，再写入 home_banner 的 title/image_url/sort_order/status。建议使用与截图顶部区域一致的正方形图片，前端等比完整显示。不要将整张手机截图作为宣传图。默认 disabled，需要发布时设置 active。此次不约定点击跳转。

## 验证

前端：`npm test`、`npm run build`。
后端：`mvn test`；真实数据库已建表后执行 `mvn -Dtest=BannerIT test`，事务回滚验证上下架、时间窗口、删除、排序及空列表，不提交测试数据。

手动验收：登录首页，配置两张图片检查四秒自动切换和触摸滑动；单张不轮播、不显示指示点；零张显示空态；断网失败可重试；错误图片显示加载失败。正式图片、手机触摸及生产投放另行验收。
