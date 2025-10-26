-- =================================================================
-- 《失控法印》完整数据库设计
-- =================================================================

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS GameDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE GameDB;

-- =================================================================
-- 用户相关表
-- =================================================================

-- 2. 用户表 (users)
CREATE TABLE IF NOT EXISTS users (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID，主键，自增',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名，唯一且不能为空',
    `password` VARCHAR(255) NOT NULL COMMENT '用户密码'
) COMMENT='用户信息表';

-- 3. 英雄表 (heroes) - 存储印刻师信息
CREATE TABLE IF NOT EXISTS heroes (
    `hero_name` VARCHAR(50) PRIMARY KEY COMMENT '英雄姓名，主键',
    `talent_name` VARCHAR(100) NOT NULL COMMENT '天赋名称',
    `talent_effect_type` VARCHAR(50) NOT NULL COMMENT '天赋效果类型',
    `effect_value` INT NOT NULL COMMENT '效果数值',
    `condition_value` INT NOT NULL COMMENT '条件数值'
) COMMENT='英雄/印刻师信息表';

-- =================================================================
-- 游戏相关表
-- =================================================================

-- 4. 游戏记录表 (game_records)
CREATE TABLE IF NOT EXISTS game_records (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID，主键，自增',
    `user_id` BIGINT NOT NULL COMMENT '关联的用户ID',
    `hero_used` VARCHAR(50) NOT NULL COMMENT '使用的英雄名称',
    `result` VARCHAR(10) NOT NULL COMMENT '对局结果：WIN, LOSS',
    `match_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '对局结束时间',
    
    FOREIGN KEY (`user_id`) REFERENCES users(`id`) ON DELETE CASCADE
) COMMENT='游戏对局记录表';

-- =================================================================
-- 卡牌相关表
-- =================================================================

-- 5. 卡牌表 (cards) - 存储所有法印牌信息
CREATE TABLE IF NOT EXISTS cards (
    `card_name` VARCHAR(100) PRIMARY KEY COMMENT '卡牌名称，主键',
    `damage` INT DEFAULT 0 COMMENT '伤害值',
    `healing` INT DEFAULT 0 COMMENT '回复值',
    `backlash_cost` INT DEFAULT 0 COMMENT '不稳定性消耗（正数增加，负数减少）',
    `self_backlash_reduce` INT DEFAULT 0 COMMENT '自身反噬降低',
    `opponent_backlash_increase` INT DEFAULT 0 COMMENT '对手反噬增加',
    `draw_weight` INT DEFAULT 1 COMMENT '抽取权重（数值越高，抽到的概率越大）'
) COMMENT='卡牌基础信息表';


-- =================================================================
-- 索引优化
-- =================================================================

-- 为用户表创建索引
CREATE INDEX idx_users_id ON users(id);
CREATE INDEX idx_users_username ON users(username);

-- 为游戏记录表创建索引
CREATE INDEX idx_game_records_user_id ON game_records(user_id);
CREATE INDEX idx_game_records_hero_used ON game_records(hero_used);
CREATE INDEX idx_game_records_match_time ON game_records(match_time);
CREATE INDEX idx_game_records_result ON game_records(result);

-- 为卡牌表创建索引
CREATE INDEX idx_cards_card_name ON cards(card_name);

-- =================================================================
-- 初始化数据
-- =================================================================

-- 插入英雄数据
INSERT INTO heroes (hero_name, talent_name, talent_effect_type, effect_value, condition_value) VALUES
('伊格尼斯', '狂热之心', 'BONUS_DAMAGE_ON_HIGH_BACKLASH', 3, 8),
('塞拉斯', '静心冥想', 'EXTRA_BACKLASH_REDUCTION_PER_TURN', 1, 0);

-- 插入卡牌示例数据（根据Adjustment.md中的7张卡牌设计）
INSERT INTO cards (card_name, damage, healing, backlash_cost, self_backlash_reduce, opponent_backlash_increase, draw_weight) VALUES
('魔力飞弹', 3, 0, 2, 0, 0, 25),
('炎爆术', 12, 0, 8, 0, 0, 10),
('生命回流', 0, 5, 3, 0, 0, 20),
('精神冥想', 0, 0, 1, 4, 0, 20),
('能量符文', 0, 0, 4, 8, 0, 12),
('腐蚀诅咒', 2, 0, 3, 0, 4, 15),
('连锁闪电', 7, 0, 5, 0, 0, 18);