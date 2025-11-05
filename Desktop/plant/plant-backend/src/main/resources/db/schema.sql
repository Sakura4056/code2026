-- 植物养护管理系统 - 完整数据库结构脚本
-- 版本：2.0
-- 包含所有功能模块的完整表结构
-- 适用于新建数据库或完全重建

CREATE DATABASE IF NOT EXISTS plant_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE plant_db;

-- ============================================
-- 1. 用户表
-- ============================================
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户唯一ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名（登录用）',
    password VARCHAR(100) NOT NULL COMMENT '加密后的密码（BCrypt）',
    phone VARCHAR(20) UNIQUE COMMENT '手机号（可选）',
    nickname VARCHAR(50) COMMENT '用户昵称',
    email VARCHAR(100) COMMENT '邮箱地址（用于接收提醒邮件）',
    avatar VARCHAR(255) COMMENT '头像URL',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '用户角色（ADMIN-管理员/USER-普通用户）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 用户设置表（邮箱提醒等个人设置）
-- ============================================
CREATE TABLE IF NOT EXISTS t_user_setting (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '设置ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    email_remind_enabled TINYINT DEFAULT 0 COMMENT '邮箱提醒开关（0-关闭/1-开启）',
    email_remind_time VARCHAR(10) DEFAULT '08:00' COMMENT '邮箱提醒时间（格式：HH:mm）',
    -- 自定义邮箱配置
    custom_email_enabled TINYINT DEFAULT 0 COMMENT '是否使用自定义邮箱发送（0-使用系统默认/1-使用自定义）',
    custom_smtp_host VARCHAR(100) COMMENT '自定义SMTP服务器地址（如：smtp.qq.com）',
    custom_smtp_port INT DEFAULT 587 COMMENT '自定义SMTP端口（587-TLS，465-SSL）',
    custom_email_username VARCHAR(100) COMMENT '自定义发件人邮箱账号',
    custom_email_password VARCHAR(200) COMMENT '自定义邮箱授权码/密码（加密存储）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户设置表';

-- ============================================
-- 3. 植物信息库表（包含审核功能）
-- ============================================
CREATE TABLE IF NOT EXISTS t_plant_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '植物唯一ID',
    name VARCHAR(100) NOT NULL COMMENT '植物名称（如：绿萝）',
    family VARCHAR(100) COMMENT '科属（如：天南星科）',
    light_demand VARCHAR(50) COMMENT '光照需求（如：散射光）',
    water_demand VARCHAR(50) COMMENT '水分需求（如：每周2次）',
    temp_range VARCHAR(50) COMMENT '适宜温度（如：15-28℃）',
    soil_req VARCHAR(100) COMMENT '土壤要求（如：疏松肥沃）',
    disease VARCHAR(255) COMMENT '常见病虫害',
    care_cycle VARCHAR(50) COMMENT '基础养护周期（如：浇水3天/次）',
    intro TEXT COMMENT '植物简介',
    -- 审核相关字段
    status TINYINT DEFAULT 1 COMMENT '状态（0-待审核/1-已审核通过/2-已拒绝）',
    submit_user_id BIGINT COMMENT '提交用户ID（用户提交的植物信息）',
    audit_user_id BIGINT COMMENT '审核用户ID（管理员）',
    audit_time DATETIME COMMENT '审核时间',
    audit_reason VARCHAR(255) COMMENT '审核原因/备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    INDEX idx_name (name),
    INDEX idx_status (status),
    INDEX idx_submit_user_id (submit_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='植物信息库表';

-- ============================================
-- 4. 用户植物表
-- ============================================
CREATE TABLE IF NOT EXISTS t_user_plant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关联ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    plant_info_id BIGINT NOT NULL COMMENT '关联植物信息库ID',
    nickname VARCHAR(100) COMMENT '植物昵称（如：小绿）',
    placement VARCHAR(100) COMMENT '摆放位置（如：阳台）',
    status TINYINT DEFAULT 0 COMMENT '状态（0-存活/1-枯萎/2-移栽）',
    add_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (plant_info_id) REFERENCES t_plant_info(id) ON DELETE RESTRICT,
    INDEX idx_user_id (user_id),
    INDEX idx_plant_info_id (plant_info_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户植物表';

-- ============================================
-- 5. 养护计划表
-- ============================================
CREATE TABLE IF NOT EXISTS t_care_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '计划ID',
    user_plant_id BIGINT NOT NULL COMMENT '关联用户植物ID',
    plan_type VARCHAR(50) NOT NULL COMMENT '计划类型（浇水/施肥/修剪/除虫）',
    cycle INT NOT NULL COMMENT '养护周期（单位：天）',
    next_exec_time DATETIME NOT NULL COMMENT '下次执行时间',
    is_remind TINYINT DEFAULT 1 COMMENT '是否推送提醒（0-否/1-是）',
    remind_way VARCHAR(50) DEFAULT '邮件' COMMENT '提醒方式（仅支持邮件）',
    adjust_reason VARCHAR(255) COMMENT '计划调整原因（如：雨天延后）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    FOREIGN KEY (user_plant_id) REFERENCES t_user_plant(id) ON DELETE CASCADE,
    INDEX idx_user_plant_id (user_plant_id),
    INDEX idx_next_exec_time (next_exec_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='养护计划表';

-- ============================================
-- 6. 养护记录表
-- ============================================
CREATE TABLE IF NOT EXISTS t_care_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_plant_id BIGINT NOT NULL COMMENT '关联用户植物ID',
    care_type VARCHAR(50) NOT NULL COMMENT '养护类型',
    care_time DATETIME NOT NULL COMMENT '养护时间',
    water_volume DECIMAL(5,2) COMMENT '洒水用量（单位：L）',
    fertilizer VARCHAR(100) COMMENT '施肥类型/用量（如：复合肥5g）',
    growth_status TEXT COMMENT '植物生长状态描述',
    photo_id BIGINT COMMENT '关联相册照片ID（可选）',
    remarks VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_plant_id) REFERENCES t_user_plant(id) ON DELETE CASCADE,
    FOREIGN KEY (photo_id) REFERENCES t_growth_album(id) ON DELETE SET NULL,
    INDEX idx_user_plant_id (user_plant_id),
    INDEX idx_care_time (care_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='养护记录表';

-- ============================================
-- 7. 成长相册表
-- ============================================
CREATE TABLE IF NOT EXISTS t_growth_album (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '照片ID',
    user_plant_id BIGINT NOT NULL COMMENT '关联用户植物ID',
    photo_url VARCHAR(255) NOT NULL COMMENT '照片OSS存储URL',
    upload_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    remarks VARCHAR(255) COMMENT '照片备注（如：发芽第3天）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_plant_id) REFERENCES t_user_plant(id) ON DELETE CASCADE,
    INDEX idx_user_plant_id (user_plant_id),
    INDEX idx_upload_time (upload_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成长相册表';

-- ============================================
-- 8. 定位天气表
-- ============================================
CREATE TABLE IF NOT EXISTS t_location_weather (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    longitude DECIMAL(10,6) NOT NULL COMMENT '经度',
    latitude DECIMAL(10,6) NOT NULL COMMENT '纬度',
    city VARCHAR(50) COMMENT '城市名称（如：北京）',
    weather VARCHAR(50) COMMENT '天气状况（如：晴）',
    temperature DECIMAL(5,2) COMMENT '温度（单位：℃）',
    humidity INT COMMENT '湿度（单位：%）',
    precipitation DECIMAL(5,2) COMMENT '降水量（单位：mm）',
    wind_power VARCHAR(50) COMMENT '风力（如：3级微风）',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '天气更新时间',
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_id (user_id),
    INDEX idx_update_time (update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定位天气表';

-- ============================================
-- 初始数据
-- ============================================

-- 插入初始植物信息数据
INSERT INTO t_plant_info (name, family, light_demand, water_demand, temp_range, soil_req, disease, care_cycle, intro, status) VALUES
('绿萝', '天南星科', '散射光', '每周2次', '15-28℃', '疏松肥沃', '叶斑病、蚜虫', '浇水4天/次', '绿萝是一种常见的室内观叶植物，适应性强，易于养护。', 1),
('多肉', '景天科', '充足阳光', '每周1次', '10-30℃', '排水良好的沙质土', '根腐病、介壳虫', '浇水7天/次', '多肉植物耐旱性强，适合新手养护。', 1),
('吊兰', '百合科', '散射光', '每周2次', '15-25℃', '疏松肥沃', '叶尖枯黄', '浇水4天/次', '吊兰是优秀的空气净化植物。', 1),
('君子兰', '石蒜科', '半阴', '每周1次', '15-25℃', '疏松肥沃', '软腐病', '浇水7天/次', '君子兰叶片宽厚，花朵美观。', 1),
('发财树', '木棉科', '散射光', '每3天1次', '20-30℃', '疏松排水良好', '叶斑病', '浇水3天/次', '发财树寓意吉祥，是常见的室内绿植。', 1);
