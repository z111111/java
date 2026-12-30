CREATE DATABASE IF NOT EXISTS `fxh` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `fxh`;

-- ============================================================
-- 凤香荟小程序 · 切片 1：登录与账户 建表 DDL
-- 对应原型：docs/prototype/fxh/index.html（login / profile / changePwd）
-- 适用：MySQL 5.7+ / InnoDB / utf8mb4
-- 约定：所有表含审计字段与逻辑删除字段；密码 BCrypt 加密；验证码不存明文
-- ============================================================

-- 1. 用户主表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_code` VARCHAR(32) NOT NULL COMMENT '用户编码：终端 ZD000128 / 促销员 YXY0007',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号（登录账号，唯一）',
  `password_hash` VARCHAR(100) NOT NULL COMMENT '密码哈希（BCrypt）',
  `token_version` BIGINT NOT NULL DEFAULT 0 COMMENT '密码重置后递增，令旧登录凭证失效',
  `real_name` VARCHAR(64) NOT NULL COMMENT '姓名/名称（个人中心可修改）',
  `role` VARCHAR(20) NOT NULL COMMENT '角色：terminal-终端门店，promoter-促销员',
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '账号状态：pending-待开通，active-正常，disabled-停用',
  `agreement_version` VARCHAR(20) DEFAULT NULL COMMENT '已同意的《用户隐私协议》版本',
  `agree_time` DATETIME DEFAULT NULL COMMENT '同意隐私协议时间',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(64) DEFAULT NULL COMMENT '最后登录IP',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT 'system' COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-否，1-是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_code` (`user_code`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_role_status` (`role`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户主表';

-- 2. 经销商基础表（切片 1 仅用于账户关联，后续签收/集盖兑奖共用）
CREATE TABLE IF NOT EXISTS `base_dealer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dealer_code` VARCHAR(32) NOT NULL COMMENT '经销商编码：JXS00001 / 100005090',
  `dealer_name` VARCHAR(128) NOT NULL COMMENT '经销商名称',
  `status` VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态：active-正常，disabled-停用',
  `create_by` VARCHAR(64) DEFAULT 'system' COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-否，1-是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dealer_code` (`dealer_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='经销商基础表';

-- 3. 终端门店信息表（终端角色专属，关联 sys_user）
CREATE TABLE IF NOT EXISTS `terminal_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '关联 sys_user.id',
  `terminal_code` VARCHAR(32) NOT NULL COMMENT '终端编码',
  `terminal_name` VARCHAR(128) NOT NULL COMMENT '终端名称：西凤酒凤翔旗舰店',
  `org_name` VARCHAR(128) DEFAULT NULL COMMENT '所属组织：宝鸡市凤翔区西凤酒旗舰店',
  `dealer_id` BIGINT DEFAULT NULL COMMENT '上游经销商ID，关联 base_dealer.id',
  `province` VARCHAR(32) DEFAULT NULL COMMENT '省',
  `city` VARCHAR(32) DEFAULT NULL COMMENT '市',
  `district` VARCHAR(32) DEFAULT NULL COMMENT '区/县',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
  `contact_name` VARCHAR(64) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `status` VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态：active-正常，disabled-停用',
  `create_by` VARCHAR(64) DEFAULT 'system' COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-否，1-是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_terminal_code` (`terminal_code`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_dealer_id` (`dealer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='终端门店信息表';

-- 4. 促销员信息表（促销员角色专属，关联 sys_user）
CREATE TABLE IF NOT EXISTS `promoter_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '关联 sys_user.id',
  `promoter_code` VARCHAR(32) NOT NULL COMMENT '促销员编码：YXY0007',
  `org_name` VARCHAR(128) DEFAULT NULL COMMENT '所属组织：陕西西凤酒营销管理公司 · 宝鸡片区',
  `region_name` VARCHAR(64) DEFAULT NULL COMMENT '所属片区：宝鸡片区',
  `dealer_id` BIGINT DEFAULT NULL COMMENT '关联经销商ID（只读，由经销商维护）',
  `terminal_id` BIGINT DEFAULT NULL COMMENT '关联终端ID（只读，由经销商维护）',
  `status` VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态：active-正常，disabled-停用',
  `create_by` VARCHAR(64) DEFAULT 'system' COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-否，1-是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_promoter_code` (`promoter_code`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_dealer_id` (`dealer_id`),
  KEY `idx_terminal_id` (`terminal_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='促销员信息表';

-- 5. 短信验证码表（不存明文，按手机号+场景限流）
CREATE TABLE IF NOT EXISTS `sys_sms_code` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `phone` VARCHAR(20) NOT NULL COMMENT '接收手机号',
  `scene` VARCHAR(20) NOT NULL COMMENT '场景：login-验证码登录，reset_pwd-修改密码',
  `code_hash` VARCHAR(100) NOT NULL COMMENT '验证码哈希（BCrypt/SHA-256 加盐）',
  `expire_time` DATETIME NOT NULL COMMENT '过期时间',
  `used` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已使用：0-否，1-是',
  `send_ip` VARCHAR(64) DEFAULT NULL COMMENT '发送来源IP',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`id`),
  KEY `idx_phone_scene_time` (`phone`, `scene`, `create_time`),
  KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='短信验证码表';

-- 6. 登录日志表（用于风控与问题追溯）
CREATE TABLE IF NOT EXISTS `sys_login_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '用户ID（登录失败且手机号不存在时为空）',
  `phone` VARCHAR(20) NOT NULL COMMENT '登录手机号',
  `role` VARCHAR(20) DEFAULT NULL COMMENT '登录角色：terminal / promoter',
  `login_type` VARCHAR(20) NOT NULL COMMENT '登录方式：password-密码，sms-验证码',
  `ip` VARCHAR(64) DEFAULT NULL COMMENT '登录IP',
  `user_agent` VARCHAR(255) DEFAULT NULL COMMENT '客户端标识',
  `result` VARCHAR(20) NOT NULL COMMENT '结果：success-成功，fail-失败',
  `fail_reason` VARCHAR(128) DEFAULT NULL COMMENT '失败原因',
  `login_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`id`),
  KEY `idx_phone_time` (`phone`, `login_time`),
  KEY `idx_user_time` (`user_id`, `login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='登录日志表';

