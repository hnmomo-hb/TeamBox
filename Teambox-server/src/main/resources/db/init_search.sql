-- 全局搜索 - ALTER resource 表增加全文索引
ALTER TABLE `resource` ADD COLUMN IF NOT EXISTS `search_text` TEXT;
ALTER TABLE `resource` ADD FULLTEXT INDEX IF NOT EXISTS `ft_search` (`name`, `search_text`);
