CREATE TABLE IF NOT EXISTS app_user (
    id BIGINT PRIMARY KEY,
    username VARCHAR(64),
    email VARCHAR(128),
    phone VARCHAR(32),
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(64),
    avatar_url VARCHAR(512),
    wechat_openid VARCHAR(128),
    status TINYINT NOT NULL DEFAULT 1,
    last_login_at DATETIME,
    last_login_ip VARCHAR(64),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_app_user_username (username),
    UNIQUE KEY uk_app_user_email (email),
    UNIQUE KEY uk_app_user_phone (phone),
    UNIQUE KEY uk_app_user_wechat (wechat_openid),
    INDEX idx_app_user_status (status)
);

CREATE TABLE IF NOT EXISTS app_membership (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    level VARCHAR(16) NOT NULL DEFAULT 'free',
    start_at DATETIME NOT NULL,
    expire_at DATETIME,
    source VARCHAR(32) NOT NULL DEFAULT 'manual',
    remark VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_app_membership_user_active (user_id, level, start_at),
    INDEX idx_app_membership_level (level, expire_at)
);

CREATE TABLE IF NOT EXISTS app_user_favorite (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    match_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_app_user_favorite_user_match (user_id, match_id),
    INDEX idx_app_user_favorite_user (user_id, created_at)
);

INSERT INTO app_membership (id, user_id, level, start_at, expire_at, source, remark)
SELECT 1, 1, 'free', NOW(), NULL, 'manual', '默认会员等级'
WHERE NOT EXISTS (SELECT 1 FROM app_membership WHERE user_id = 1 AND level = 'free');