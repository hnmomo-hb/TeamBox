-- 分享链接表
CREATE TABLE IF NOT EXISTS `share_link` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY,
    `resource_id` BIGINT NOT NULL,
    `code`        VARCHAR(32) NOT NULL UNIQUE COMMENT '短链接码',
    `password`    VARCHAR(100) COMMENT '访问密码',
    `expire_time` DATETIME COMMENT '过期时间',
    `permissions` INT DEFAULT 1 COMMENT '1只读 2可评论',
    `is_disabled` TINYINT DEFAULT 0,
    `creator_id`  BIGINT,
    `create_time` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 通知表
CREATE TABLE IF NOT EXISTS `notification` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id`     BIGINT NOT NULL COMMENT '接收通知的用户',
    `type`        VARCHAR(30) NOT NULL COMMENT 'SHARE/COMMENT/MENTION/SYSTEM',
    `content`     VARCHAR(500) NOT NULL,
    `resource_id` BIGINT COMMENT '关联资源',
    `is_read`     TINYINT DEFAULT 0,
    `create_time` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
