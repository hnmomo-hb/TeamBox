-- ============================================
-- TeamBox 电子表格快照 初始化SQL
-- ============================================

CREATE TABLE IF NOT EXISTS `sheet_snapshot` (
    `id`              BIGINT   AUTO_INCREMENT PRIMARY KEY,
    `resource_id`     BIGINT   NOT NULL COMMENT '关联resource表',
    `version_number`  INT      DEFAULT 1,
    `sheet_json`      LONGTEXT NOT NULL COMMENT '电子表格JSON快照',
    `creator_id`      BIGINT,
    `create_time`     DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电子表格快照版本表';
