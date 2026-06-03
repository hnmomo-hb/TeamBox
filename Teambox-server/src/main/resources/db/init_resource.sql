-- ============================================
-- TeamBox 统一资源管理与目录树 初始化SQL
-- ============================================

CREATE TABLE IF NOT EXISTS `resource` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `space_id`    BIGINT       NOT NULL COMMENT '所属空间',
    `parent_id`   BIGINT       DEFAULT NULL COMMENT '父节点ID，NULL表示根节点',
    `name`        VARCHAR(200) NOT NULL COMMENT '名称',
    `type`        VARCHAR(20)  NOT NULL COMMENT '类型：FOLDER/DOC/SHEET/TABLE/MINDMAP',
    `sort_order`  DOUBLE       DEFAULT 0 COMMENT '排序序号',
    `creator_id`  BIGINT       NOT NULL,
    `create_time` DATETIME,
    `update_time` DATETIME,
    `is_deleted`  INT          DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源表';

CREATE TABLE IF NOT EXISTS `tag` (
    `id`          BIGINT      AUTO_INCREMENT PRIMARY KEY,
    `space_id`    BIGINT      NOT NULL,
    `name`        VARCHAR(50) NOT NULL,
    `color`       VARCHAR(20) DEFAULT '#3370FF',
    `create_time` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

CREATE TABLE IF NOT EXISTS `resource_tag` (
    `resource_id` BIGINT NOT NULL,
    `tag_id`      BIGINT NOT NULL,
    PRIMARY KEY (resource_id, tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源标签关联表';

-- === 测试数据 ===

-- 根文件夹
INSERT INTO `resource` (id, space_id, parent_id, name, type, sort_order, creator_id, create_time, update_time)
SELECT 1, 1, NULL, '文档库', 'FOLDER', 0, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `resource` WHERE id = 1);

-- 子文件夹
INSERT INTO `resource` (id, space_id, parent_id, name, type, sort_order, creator_id, create_time, update_time)
SELECT 2, 1, 1, '产品文档', 'FOLDER', 0, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `resource` WHERE id = 2);

INSERT INTO `resource` (id, space_id, parent_id, name, type, sort_order, creator_id, create_time, update_time)
SELECT 3, 1, 1, '技术文档', 'FOLDER', 1, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `resource` WHERE id = 3);

-- 文档资源
INSERT INTO `resource` (id, space_id, parent_id, name, type, sort_order, creator_id, create_time, update_time)
SELECT 4, 1, 2, 'Q3 产品路线图', 'DOC', 0, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `resource` WHERE id = 4);

INSERT INTO `resource` (id, space_id, parent_id, name, type, sort_order, creator_id, create_time, update_time)
SELECT 5, 1, 2, '用户反馈汇总', 'DOC', 1, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `resource` WHERE id = 5);

INSERT INTO `resource` (id, space_id, parent_id, name, type, sort_order, creator_id, create_time, update_time)
SELECT 6, 1, 3, '系统架构设计', 'DOC', 0, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `resource` WHERE id = 6);

INSERT INTO `resource` (id, space_id, parent_id, name, type, sort_order, creator_id, create_time, update_time)
SELECT 7, 1, 3, 'API 接口规范', 'DOC', 1, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `resource` WHERE id = 7);

-- 标签
INSERT INTO `tag` (id, space_id, name, color, create_time)
SELECT 1, 1, '重要', '#F53F3F', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `tag` WHERE id = 1);

INSERT INTO `tag` (id, space_id, name, color, create_time)
SELECT 2, 1, '迭代中', '#FF8F1F', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `tag` WHERE id = 2);

INSERT INTO `tag` (id, space_id, name, color, create_time)
SELECT 3, 1, '已完成', '#00B578', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `tag` WHERE id = 3);

-- 资源标签关联
INSERT IGNORE INTO `resource_tag` (resource_id, tag_id) VALUES (4, 1);
INSERT IGNORE INTO `resource_tag` (resource_id, tag_id) VALUES (4, 2);
INSERT IGNORE INTO `resource_tag` (resource_id, tag_id) VALUES (6, 1);
