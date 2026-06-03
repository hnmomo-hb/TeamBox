-- ============================================
-- TeamBox 应用表格（多维表格）初始化SQL
-- ============================================

CREATE TABLE IF NOT EXISTS `table_schema` (
    `id`                     BIGINT   AUTO_INCREMENT PRIMARY KEY,
    `resource_id`            BIGINT   NOT NULL COMMENT '关联resource表',
    `field_definitions_json` LONGTEXT NOT NULL COMMENT '字段定义JSON数组',
    `update_time`            DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表格字段定义表';

CREATE TABLE IF NOT EXISTS `table_row` (
    `id`            BIGINT   AUTO_INCREMENT PRIMARY KEY,
    `resource_id`   BIGINT   NOT NULL COMMENT '所属应用表格resource_id',
    `row_data_json` LONGTEXT NOT NULL COMMENT '行数据JSON',
    `sort_order`    DOUBLE   DEFAULT 0,
    `creator_id`    BIGINT,
    `create_time`   DATETIME,
    `update_time`   DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表格数据行表';
