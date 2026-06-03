-- 模板表
CREATE TABLE IF NOT EXISTS `doc_template` (
    `id`           BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name`         VARCHAR(200) NOT NULL,
    `description`  VARCHAR(500),
    `category`     VARCHAR(50) COMMENT '会议纪要/周报/需求文档/项目计划/其他',
    `content_json` LONGTEXT NOT NULL,
    `type`         VARCHAR(20) DEFAULT 'DOC',
    `scope`        INT DEFAULT 1 COMMENT '1空间模板 2公共模板',
    `space_id`     BIGINT,
    `use_count`    INT DEFAULT 0,
    `creator_id`   BIGINT,
    `create_time`  DATETIME,
    `update_time`  DATETIME,
    `is_deleted`   INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id`     BIGINT NOT NULL,
    `resource_id` BIGINT NOT NULL,
    `create_time` DATETIME,
    UNIQUE KEY `uk_user_resource` (`user_id`, `resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id`     BIGINT NOT NULL,
    `username`    VARCHAR(50),
    `action`      VARCHAR(50) NOT NULL,
    `target_type` VARCHAR(30),
    `target_id`   BIGINT,
    `detail`      VARCHAR(500),
    `ip`          VARCHAR(50),
    `create_time` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入几个公共模板
INSERT INTO `doc_template` (id, name, description, category, content_json, type, scope, use_count, creator_id, create_time, update_time)
SELECT 1, '会议纪要', '标准会议纪要模板，包含会议信息、参会人员、讨论议题、决议事项', '会议纪要',
  '{"type":"doc","content":[{"type":"heading","attrs":{"level":1},"content":[{"type":"text","text":"会议纪要"}]},{"type":"paragraph","content":[{"type":"text","text":"会议时间："}]},{"type":"paragraph","content":[{"type":"text","text":"参会人员："}]},{"type":"heading","attrs":{"level":2},"content":[{"type":"text","text":"讨论议题"}]},{"type":"paragraph"},{"type":"heading","attrs":{"level":2},"content":[{"type":"text","text":"决议事项"}]},{"type":"paragraph"}]}',
  'DOC', 2, 0, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `doc_template` WHERE id = 1);

INSERT INTO `doc_template` (id, name, description, category, content_json, type, scope, use_count, creator_id, create_time, update_time)
SELECT 2, '周报模板', '团队周报模板，包含本周工作、下周计划、风险与问题', '周报',
  '{"type":"doc","content":[{"type":"heading","attrs":{"level":1},"content":[{"type":"text","text":"周报"}]},{"type":"heading","attrs":{"level":2},"content":[{"type":"text","text":"本周工作"}]},{"type":"bulletList","content":[{"type":"listItem","content":[{"type":"paragraph","content":[{"type":"text","text":"项目A：完成UI设计"}]}]}]},{"type":"heading","attrs":{"level":2},"content":[{"type":"text","text":"下周计划"}]},{"type":"bulletList","content":[{"type":"listItem","content":[{"type":"paragraph"}]}]},{"type":"heading","attrs":{"level":2},"content":[{"type":"text","text":"风险与问题"}]},{"type":"paragraph"}]}',
  'DOC', 2, 0, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `doc_template` WHERE id = 2);

INSERT INTO `doc_template` (id, name, description, category, content_json, type, scope, use_count, creator_id, create_time, update_time)
SELECT 3, '需求文档模板', '产品需求文档标准模板', '需求文档',
  '{"type":"doc","content":[{"type":"heading","attrs":{"level":1},"content":[{"type":"text","text":"需求文档"}]},{"type":"heading","attrs":{"level":2},"content":[{"type":"text","text":"背景"}]},{"type":"paragraph"},{"type":"heading","attrs":{"level":2},"content":[{"type":"text","text":"需求描述"}]},{"type":"paragraph"},{"type":"heading","attrs":{"level":2},"content":[{"type":"text","text":"验收标准"}]},{"type":"paragraph"}]}',
  'DOC', 2, 0, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `doc_template` WHERE id = 3);
