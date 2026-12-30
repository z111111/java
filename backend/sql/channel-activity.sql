USE `fxh`;

CREATE TABLE IF NOT EXISTS channel_activity (
  id BIGINT NOT NULL AUTO_INCREMENT,
  activity_code VARCHAR(64) NOT NULL,
  title VARCHAR(128) NOT NULL,
  type VARCHAR(20) NOT NULL COMMENT 'profit/bc/reverse',
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  scope_text VARCHAR(255) NOT NULL,
  province VARCHAR(32) DEFAULT NULL,
  city VARCHAR(32) DEFAULT NULL,
  district VARCHAR(32) DEFAULT NULL,
  terminal_id BIGINT DEFAULT NULL COMMENT '非空时仅指定门店',
  rules TEXT NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'disabled',
  create_by VARCHAR(64) DEFAULT 'system',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_by VARCHAR(64) DEFAULT NULL,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_channel_activity_code (activity_code),
  KEY idx_channel_activity_list (deleted, status, type, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渠道扫码活动';

CREATE TABLE IF NOT EXISTS channel_activity_terminal (
  activity_id BIGINT NOT NULL,
  terminal_id BIGINT NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1 COMMENT '奖励规则明确授权门店',
  PRIMARY KEY (activity_id, terminal_id),
  KEY idx_channel_terminal (terminal_id, enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渠道活动奖励规则适用门店';

CREATE TABLE IF NOT EXISTS channel_activity_award (
  id BIGINT NOT NULL AUTO_INCREMENT,
  activity_id BIGINT NOT NULL,
  terminal_id BIGINT NOT NULL,
  award_no VARCHAR(64) NOT NULL COMMENT '唯一中奖记录编号',
  title VARCHAR(128) NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_channel_award_no (award_no),
  KEY idx_channel_award_count (activity_id, terminal_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渠道活动实际中奖记录（本切片只读）';
