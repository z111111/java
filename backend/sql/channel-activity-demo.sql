-- 本地演示活动；不创建账号，不授权其他门店，不覆盖已有活动配置。
USE `fxh`;
START TRANSACTION;
INSERT INTO channel_activity (activity_code, title, type, start_date, end_date, scope_text, terminal_id, rules, sort_order, status)
SELECT d.code, d.title, d.type, d.starts, d.ends, '本地测试门店 · 本门店', t.id,
       '本地演示活动，仅用于活动列表和详情联调。\n展示范围以当前门店授权为准。\n活动页面不执行扫码、兑奖或资金发放。', d.sort_order, 'active'
FROM terminal_info t JOIN sys_user u ON u.id = t.user_id
CROSS JOIN (
    SELECT 'DEMO-CHANNEL-01' code, '红西凤 · 终端扫码分利活动' title, 'profit' type, DATE_SUB(CURRENT_DATE, INTERVAL 30 DAY) starts, DATE_ADD(CURRENT_DATE, INTERVAL 90 DAY) ends, 10 sort_order
    UNION ALL SELECT 'DEMO-CHANNEL-02', '凤香经典 · 终端开瓶分利（第二期）', 'profit', DATE_ADD(CURRENT_DATE, INTERVAL 15 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 120 DAY), 20
    UNION ALL SELECT 'DEMO-CHANNEL-03', '红西凤 BC 联动 · 终端与消费者双向奖励', 'bc', DATE_SUB(CURRENT_DATE, INTERVAL 15 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 60 DAY), 30
    UNION ALL SELECT 'DEMO-CHANNEL-04', '绿瓶西凤 BC 联动（宝鸡试点）', 'bc', DATE_SUB(CURRENT_DATE, INTERVAL 90 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 10 DAY), 40
    UNION ALL SELECT 'DEMO-CHANNEL-05', '凤香好礼 · 反向扫码活动', 'reverse', DATE_SUB(CURRENT_DATE, INTERVAL 10 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY), 50
    UNION ALL SELECT 'DEMO-CHANNEL-06', '西凤甄选 · 反向活动（第二期）', 'reverse', DATE_ADD(CURRENT_DATE, INTERVAL 20 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 90 DAY), 60
) d
WHERE u.user_code = 'ZDTEST001' AND u.phone = '13800000000' AND u.role = 'terminal'
  AND u.deleted = 0 AND t.deleted = 0 AND t.status = 'active'
  AND NOT EXISTS (SELECT 1 FROM channel_activity existing WHERE existing.activity_code = d.code);

INSERT INTO channel_activity_terminal (activity_id, terminal_id)
SELECT a.id, t.id FROM channel_activity a
JOIN terminal_info t ON t.id = a.terminal_id
JOIN sys_user u ON u.id = t.user_id
WHERE a.activity_code IN ('DEMO-CHANNEL-01','DEMO-CHANNEL-02','DEMO-CHANNEL-03','DEMO-CHANNEL-04','DEMO-CHANNEL-05','DEMO-CHANNEL-06')
  AND u.user_code = 'ZDTEST001' AND u.phone = '13800000000' AND u.deleted = 0 AND t.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM channel_activity_terminal g WHERE g.activity_id = a.id AND g.terminal_id = t.id);
COMMIT;
-- 演示不伪造中奖记录，初始命中奖励条数为 0。
