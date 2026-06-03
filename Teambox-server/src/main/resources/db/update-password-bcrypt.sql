-- ============================================
-- 将现有用户的明文密码更新为 BCrypt 加密
-- BCrypt('123456') = $2b$10$nrs7ypWYdHNsg9DiMpVljunVYK9yKvLTClF.aSMCOK/yExbucOJ8S
-- 如需自行生成，可运行 Python:
--   python -c "import bcrypt; print(bcrypt.hashpw(b'123456', bcrypt.gensalt(10)).decode())"
-- 或使用 Spring Security:
--   new BCryptPasswordEncoder().encode("123456")
-- ============================================

-- 更新所有用户密码为 BCrypt('123456')
UPDATE `user` SET `password` = '$2b$10$nrs7ypWYdHNsg9DiMpVljunVYK9yKvLTClF.aSMCOK/yExbucOJ8S';

-- 如果没有 user 表数据，先插入测试用户（密码为 BCrypt 加密的 '123456'）
INSERT INTO `user` (username, password, nickname, email, role, status, create_time, update_time)
SELECT 'admin', '$2b$10$nrs7ypWYdHNsg9DiMpVljunVYK9yKvLTClF.aSMCOK/yExbucOJ8S', '管理员', 'admin@teambox.com', 'ADMIN', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE username = 'admin');
