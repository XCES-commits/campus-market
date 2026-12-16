-- 校园二手交易平台 数据库初始化脚本
-- 用法：mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS campus_market
    DEFAULT CHARSET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE campus_market;

-- 用户
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    username      VARCHAR(32)  NOT NULL,
    password_hash CHAR(60)     NOT NULL COMMENT 'BCrypt 加密后固定60位',
    nickname      VARCHAR(32)  NOT NULL DEFAULT '',
    avatar_url    VARCHAR(255) DEFAULT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

-- 商品
CREATE TABLE IF NOT EXISTS items (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    seller_id   BIGINT UNSIGNED NOT NULL,
    title       VARCHAR(64)   NOT NULL,
    description TEXT,
    price       DECIMAL(10,2) NOT NULL,
    category    VARCHAR(32)   NOT NULL DEFAULT 'other',
    status      TINYINT       NOT NULL DEFAULT 0 COMMENT '0在售 1已售 2下架',
    cover_url   VARCHAR(255)  DEFAULT NULL,
    view_count  INT UNSIGNED  NOT NULL DEFAULT 0,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_seller (seller_id),
    KEY idx_status_created (status, created_at),
    KEY idx_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品';

-- 商品图片
CREATE TABLE IF NOT EXISTS item_images (
    id       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    item_id  BIGINT UNSIGNED NOT NULL,
    url      VARCHAR(255) NOT NULL,
    sort     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_item (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片';

-- 收藏
CREATE TABLE IF NOT EXISTS favorites (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    item_id    BIGINT UNSIGNED NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_item (user_id, item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏';
