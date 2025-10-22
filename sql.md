好的，遵照您的游戏策划案，这里是为您量身定做的MySQL数据库创建脚本。

这个脚本将创建一个名为 `source_storm_db` 的数据库，并在其中建立 `users` 和 `game_records` 两张表，完全符合您策划案中的设计。

### **MySQL 数据库创建脚本**

您可以将下面的所有SQL代码复制到MySQL客户端（如MySQL Workbench、Navicat、DBeaver或命令行）中一次性执行。

```sql
-- =================================================================
-- 游戏《失控法印：源力风暴》数据库创建脚本
-- =================================================================

-- 1. 创建数据库
-- 我们首先创建一个名为 'source_storm_db' 的数据库。
-- IF NOT EXISTS 语句可以防止在数据库已存在时报错。
CREATE DATABASE IF NOT EXISTS source_storm_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2. 切换到新创建的数据库
-- 后续的所有操作都将在这个数据库中执行。
USE source_storm_db;

-- 3. 创建用户表 (users)
-- 用于存储玩家的登录信息。
-- 我们使用 'users' 而不是 'user'，因为 'USER' 是MySQL的保留关键字，可以避免冲突。
CREATE TABLE IF NOT EXISTS users (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID，主键，自增',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名，唯一且不能为空',
    `password` VARCHAR(255) NOT NULL COMMENT '用户密码，不能为空（实际项目中应存储加密后的哈希值）',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '用户注册时间'
) COMMENT='用户信息表';

-- 4. 创建游戏记录表 (game_records)
-- 用于存储每场对局的结果，实现“保存用户游戏记录”的功能。
CREATE TABLE IF NOT EXISTS game_records (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID，主键，自增',
    `user_id` BIGINT NOT NULL COMMENT '关联的用户ID',
    `hero_used` VARCHAR(50) NOT NULL COMMENT '本局使用的英雄名',
    `result` VARCHAR(10) NOT NULL COMMENT '对局结果 (例如: WIN, LOSS)',
    `turns` INT NOT NULL COMMENT '对局持续的回合数',
    `match_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '对局结束时间',

    -- 创建外键约束，确保每条游戏记录都关联到一个真实存在的用户。
    -- ON DELETE CASCADE 表示如果用户被删除，他所有的游戏记录也会被一并删除。
    FOREIGN KEY (`user_id`) REFERENCES users(`id`) ON DELETE CASCADE
) COMMENT='游戏对局记录表';


-- =================================================================
-- 脚本执行完毕
-- =================================================================
-- 您现在拥有一个名为 source_storm_db 的数据库，
-- 以及 users 和 game_records 两张空表，可以开始进行开发了。
-- =================================================================
```

### **字段解释和设计说明**

*   **`users` 表**:
    *   `id`: 使用 `BIGINT` 作为主键，`AUTO_INCREMENT` 让数据库自动为每个新用户分配一个唯一的ID。
    *   `username`: 设置为 `VARCHAR(50)` 并添加了 `UNIQUE` 约束，保证每个用户名都是独一无二的。
    *   `password`: 设置为 `VARCHAR(255)`，这是为了给密码加密后的哈希值（如使用BCrypt算法）留出足够的存储空间。**请注意**：在实际开发中，千万不要明文存储密码！
    *   `created_at`: 记录用户的创建时间，方便后续可能的数据统计。

*   **`game_records` 表**:
    *   `user_id`: 用于和 `users` 表的 `id` 字段进行关联，这样我们就能查询到某个特定玩家的所有战绩。
    *   `hero_used`: 记录当局使用的英雄，例如 "伊格尼斯"。
    *   `result`: 记录胜负关系，可以存入 "WIN" 或 "LOSS" 这样的字符串。
    *   `turns`: 记录游戏的回合数，可以作为一项有趣的统计数据。
    *   `FOREIGN KEY`: **外键约束**是非常重要的一步。它在数据库层面保证了数据的完整性和一致性，防止出现“没有归属用户”的无效游戏记录。

现在，您的数据库已经准备就绪，可以开始编写您的SpringBoot后端代码来与它进行交互了！