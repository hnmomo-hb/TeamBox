-- ============================================
-- TeamBox 空间管理模块 初始化SQL
-- ============================================

CREATE TABLE IF NOT EXISTS `space` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `name`        VARCHAR(100) NOT NULL,
    `description` VARCHAR(500),
    `icon`        VARCHAR(255) DEFAULT 'Folder',
    `visibility`  INT          DEFAULT 0 COMMENT '0私有 1指定成员 2公开',
    `creator_id`  BIGINT       NOT NULL,
    `create_time` DATETIME,
    `update_time` DATETIME,
    `is_deleted`  INT          DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='空间表';

CREATE TABLE IF NOT EXISTS `space_member` (
    `id`          BIGINT   AUTO_INCREMENT PRIMARY KEY,
    `space_id`    BIGINT   NOT NULL,
    `user_id`     BIGINT   NOT NULL,
    `role`        INT      DEFAULT 2 COMMENT '1管理员 2编辑者 3只读',
    `create_time` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='空间成员表';

-- 插入测试空间（creator_id 对应 admin 用户，id=1）
INSERT INTO `space` (id, name, description, icon, visibility, creator_id, create_time, update_time)
SELECT 1, '产品研发团队', '产品需求、技术方案、迭代计划 — 产品与研发协同空间', 'Folder', 2, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `space` WHERE id = 1);

INSERT INTO `space` (id, name, description, icon, visibility, creator_id, create_time, update_time)
SELECT 2, '市场运营中心', '市场活动策划、运营数据分析、品牌推广素材汇总', 'Folder', 0, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `space` WHERE id = 2);

-- 插入管理员成员记录
INSERT INTO `space_member` (space_id, user_id, role, create_time)
SELECT 1, 1, 1, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `space_member` WHERE space_id = 1 AND user_id = 1);

INSERT INTO `space_member` (space_id, user_id, role, create_time)
SELECT 2, 1, 1, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `space_member` WHERE space_id = 2 AND user_id = 1);
