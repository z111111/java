# 渠道扫码活动

业务查询统一在 ChannelActivityMapper.xml，沿用全局请求追踪及 SQL 模板日志。地区比较显式采用 utf8mb4_general_ci，兼容现有门店表与新表的不同默认排序规则。

## 本次验证结果

- 后端 ChannelActivityIT 的 3 项集成测试通过，覆盖分类计数、分页、日期状态、地区和门店权限、中奖记录隔离、促销员绑定、无 JWT、非法参数及越权详情；测试数据事务回滚。连同账号、轮播、日志、忘记密码共 16 项相关测试通过。
- 前端共 16 项测试通过，包括渠道活动的分页重试、分类切换旧响应隔离、空列表及详情失败处理；生产构建通过，仍有 CSS 导出和资源体积警告。
- Chromium 390×844 实际联调通过：登录 → 首页入口 → 6 条活动（三类各 2 条）→ BC 分类 → 详情与规则；确认列表内部滚动、页面顶部固定。演示奖励记录为 0。

本次范围仅活动列表与详情，不包含扫码兑奖、发奖和活动配置后台；真实业务活动与奖励数据仍需业务验收。

## 分析与范围

当前依据为用户提供的活动列表截图。本切片先实现活动分类、分类计数、权限过滤、分页、状态及详情读取。扫码、码归属校验、奖励计算、资金发放不能由列表截图推断，需另外确认。页面中的奖励条数采用实际中奖记录数量，不把配置规则数量当作中奖数量。

## 接口约定

请求统一携带 jwt，返回现有 Result，成功 code=200。

- `GET /api/fxh/v1/channel-activities?type=all&page=1&pageSize=10`：type 为 all/profit/bc/reverse，page 从 1 开始，pageSize 为 1～50。data 为 `{records:[],total:0,page:1,pageSize:10,counts:{all:0,profit:0,bc:0,reverse:0}}`。counts 为所有可见活动分类数量，不随当前分类和分页变化。
- `GET /api/fxh/v1/channel-activities/{id}`：返回同样的活动字段和 rules（纯文本）。不存在与无权查看统一返回 40001，避免枚举其他门店活动。

活动字段：id（字符串）、title、type、startDate、endDate、scopeText、status（upcoming/ongoing/ended）、awardCount（当前门店实际中奖记录数量）、rules。按 sort_order、id 升序。开始日期包含当天，结束日期包含当天，以数据库日期计算状态。

## 数据权限

用户账号必须 active 且未删除。终端角色通过 active terminal_info 取得门店；促销员角色仅通过 active promoter_info.terminal_id 关联的 active 门店取得权限。未关联门店返回空列表；不可使用其他门店 ID 扩权。

活动必须 active 且未删除；生效范围支持全国或省/市/区组合匹配，也可指定具体门店。省市区限制必须逐项满足，不能用展示文案参与权限判断。奖励规则必须显式授权当前门店。活动范围命中和奖励规则授权同时成立才可见。列表、计数、详情共用 SQL 可见性条件。未开始与已结束但仍发布的活动均展示。

无门店归属的促销员不推测经销商下所有门店权限。截图中的门店奖励条数不表示促销员个人收益。

## 初始化和验证

已有库执行 `sql/channel-activity.sql`；脚本仅创建表，不覆盖业务数据。开发演示数据独立在 `sql/channel-activity-demo.sql`，只授权明确的本地测试账号门店。真实活动由后续管理端维护，此次不新增配置后台。
