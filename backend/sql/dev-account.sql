-- 本地开发测试账号：13800000000 / Fxh@123456，终端角色。
-- 仅手动执行，不随应用启动创建；已有同手机号账号不会被覆盖。
USE fxh;
START TRANSACTION;
INSERT INTO sys_user (user_code, phone, password_hash, real_name, role, status, remark)
SELECT 'ZDTEST001', '13800000000', '$2a$10$vYqrZrdr3P7rdw4hbbzaFOGOJje3aPtDpXztOwwOc4IXMwFbcuci2', '默认测试账号', 'terminal', 'active', '本地开发测试账号'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE phone = '13800000000');

INSERT INTO terminal_info (user_id, terminal_code, terminal_name, org_name, status)
SELECT u.id, 'TEST001', '测试终端门店', '本地测试组织', 'active'
FROM sys_user u
WHERE u.phone = '13800000000' AND u.user_code = 'ZDTEST001' AND u.role = 'terminal' AND u.deleted = 0
AND NOT EXISTS (SELECT 1 FROM terminal_info t WHERE t.user_id = u.id);
COMMIT;
