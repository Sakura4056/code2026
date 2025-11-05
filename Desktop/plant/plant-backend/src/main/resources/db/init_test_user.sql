-- 初始化测试用户账号
-- 密码使用BCrypt加密，原始密码为: 123456
-- 使用Hutool的BCrypt加密算法

USE plant_db;

-- ============================================
-- 方法一：使用API生成密码哈希（推荐）
-- ============================================
-- 1. 启动后端应用
-- 2. 访问：http://localhost:8080/api/test/generate-password?password=123456
-- 3. 复制返回的bcryptHash值
-- 4. 将哈希值替换下面的密码字段

-- ============================================
-- 方法二：直接使用注册接口（最简单）
-- ============================================
-- 直接通过前端注册页面或API注册新账号，密码设置为"123456"
-- 注册接口：POST http://localhost:8080/api/user/register
-- {
--   "username": "admin",
--   "password": "123456",
--   "nickname": "管理员",
--   "phone": "13800138000"
-- }

-- ============================================
-- 方法三：使用SQL（需要先获取正确的BCrypt哈希）
-- ============================================
-- 删除已存在的测试用户（如果存在）
DELETE FROM t_user WHERE username IN ('admin', 'test', 'user01');

-- 插入测试用户
-- 注意：下面的密码哈希值需要替换为通过API生成的正确值
-- 访问 http://localhost:8080/api/test/generate-password?password=123456 获取哈希值
INSERT INTO t_user (username, password, nickname, phone, create_time) VALUES
('admin', '$2a$10$tyFAfTvWcx4N4n/Az.deO.3RqIbB9FCd8yIEwg4Q6uQArtlpVdejW', '管理员', '13800138000', NOW()),
('test', '$2a$10$wyS.yXBp.XQE/MrkD1phz.yN6VQf5IXlkoLEyRhgaoj12cAK/wX2a', '测试用户', '13800138001', NOW()),
('user01', '$2a$10$aJ3ZTdzySFXndh076yXz/uVC.qNSrNDb7q9tQJNst/yDJCrlQsm.m', '用户01', '13800138002', NOW());

-- ============================================
-- 使用说明
-- ============================================
-- 1. 最简单的方式：直接通过前端注册页面创建账号
-- 2. 如果必须使用SQL，请先运行后端，访问 /api/test/generate-password 获取正确的哈希值
-- 3. BCrypt每次生成的哈希值都不同（因为盐值随机），但都可以验证同一个原始密码

