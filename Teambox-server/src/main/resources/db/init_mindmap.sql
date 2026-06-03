-- ============================================
-- TeamBox 思维导图 初始化SQL
-- ============================================

CREATE TABLE IF NOT EXISTS `mindmap_data` (
    `id`          BIGINT   AUTO_INCREMENT PRIMARY KEY,
    `resource_id` BIGINT   NOT NULL COMMENT '关联resource表',
    `mind_json`   LONGTEXT NOT NULL COMMENT '思维导图JSON数据',
    `creator_id`  BIGINT,
    `create_time` DATETIME,
    `update_time` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='思维导图数据表';
