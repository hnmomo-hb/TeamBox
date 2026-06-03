-- ============================================
-- TeamBox 文档内容存储 初始化SQL
-- ============================================

CREATE TABLE IF NOT EXISTS `doc_content` (
    `id`              BIGINT   AUTO_INCREMENT PRIMARY KEY,
    `resource_id`     BIGINT   NOT NULL COMMENT '关联resource表',
    `content_json`    LONGTEXT NOT NULL COMMENT '文档JSON内容',
    `plain_text`      LONGTEXT COMMENT '纯文本，用于搜索',
    `version_number`  INT      DEFAULT 1,
    `creator_id`      BIGINT,
    `create_time`     DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档内容版本表';
