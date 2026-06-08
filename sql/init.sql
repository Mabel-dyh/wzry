-- 王者荣耀 1v1 数据库初始化脚本
CREATE DATABASE IF NOT EXISTS wzry DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wzry;

CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS battle_records (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT          NOT NULL,
    kills      INT          NOT NULL DEFAULT 0,
    deaths     INT          NOT NULL DEFAULT 0,
    result     VARCHAR(10)  NOT NULL COMMENT 'WIN 或 LOSE',
    played_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_battle_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_battle_user_time (user_id, played_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
