-- 新库和已有库均可单独执行；不修改已有业务数据。
USE `fxh`;
CREATE TABLE IF NOT EXISTS `home_banner` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(128) NOT NULL COMMENT '图片替代文本',
  `image_url` VARCHAR(1024) NOT NULL COMMENT '同源图片路径或 HTTPS 图片地址',
  `sort_order` INT NOT NULL DEFAULT 0,
  `status` VARCHAR(20) NOT NULL DEFAULT 'disabled' COMMENT 'active/disabled',
  `start_time` DATETIME DEFAULT NULL COMMENT '包含开始时间，NULL 不限制',
  `end_time` DATETIME DEFAULT NULL COMMENT '不包含结束时间，NULL 不限制',
  `create_by` VARCHAR(64) DEFAULT 'system',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` VARCHAR(64) DEFAULT NULL,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_banner_visible` (`deleted`, `status`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='首页轮播图';
