CREATE TABLE IF NOT EXISTS admin_user (
    id BIGINT PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(64),
    status TINYINT NOT NULL DEFAULT 1,
    last_login_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS ai_provider (
    id BIGINT PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    api_base_url VARCHAR(255) NOT NULL,
    api_key_encrypted TEXT NOT NULL,
    model_name VARCHAR(128) NOT NULL,
    temperature DECIMAL(4,2) NOT NULL DEFAULT 0.70,
    max_tokens INT NOT NULL DEFAULT 4096,
    timeout_seconds INT NOT NULL DEFAULT 60,
    priority INT NOT NULL DEFAULT 100,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS search_provider (
    id BIGINT PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    api_url VARCHAR(255) NOT NULL,
    api_key_encrypted TEXT NOT NULL,
    provider_type VARCHAR(32) NOT NULL,
    daily_limit INT NOT NULL DEFAULT 0,
    priority INT NOT NULL DEFAULT 100,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS ai_agent (
    id BIGINT PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    provider_id BIGINT NOT NULL,
    system_prompt TEXT NOT NULL,
    user_prompt_template TEXT NOT NULL,
    output_format VARCHAR(32) NOT NULL DEFAULT 'json',
    sort_order INT NOT NULL DEFAULT 100,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_ai_agent_provider (provider_id)
);

CREATE TABLE IF NOT EXISTS football_match (
    id BIGINT PRIMARY KEY,
    external_id VARCHAR(128),
    league_name VARCHAR(128) NOT NULL,
    season VARCHAR(32),
    match_time DATETIME NOT NULL,
    home_team VARCHAR(128) NOT NULL,
    away_team VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'scheduled',
    home_score INT NULL,
    away_score INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_match_time_league_status (match_time, league_name, status)
);

CREATE TABLE IF NOT EXISTS match_odds (
    id BIGINT PRIMARY KEY,
    match_id BIGINT NOT NULL,
    odds_type VARCHAR(32) NOT NULL,
    home_win DECIMAL(8,3),
    draw DECIMAL(8,3),
    away_win DECIMAL(8,3),
    handicap DECIMAL(5,2),
    over_under_line DECIMAL(5,2),
    source VARCHAR(64),
    collect_time DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_odds_match_type_time (match_id, odds_type, collect_time)
);

CREATE TABLE IF NOT EXISTS match_news (
    id BIGINT PRIMARY KEY,
    match_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    url VARCHAR(512),
    source VARCHAR(64),
    summary TEXT,
    published_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_news_match_published (match_id, published_at)
);

CREATE TABLE IF NOT EXISTS ai_analysis_report (
    id BIGINT PRIMARY KEY,
    match_id BIGINT NOT NULL,
    report_content LONGTEXT NOT NULL,
    home_win_probability DECIMAL(5,2),
    draw_probability DECIMAL(5,2),
    away_win_probability DECIMAL(5,2),
    predicted_score VARCHAR(32),
    confidence_score INT,
    risk_level VARCHAR(32),
    compliance_status VARCHAR(32) NOT NULL DEFAULT 'pending',
    status VARCHAR(32) NOT NULL DEFAULT 'draft',
    generated_at DATETIME,
    published_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_report_match_status (match_id, status)
);

CREATE TABLE IF NOT EXISTS ai_call_log (
    id BIGINT PRIMARY KEY,
    provider_id BIGINT,
    agent_id BIGINT,
    match_id BIGINT,
    request_id VARCHAR(128),
    prompt_tokens INT NOT NULL DEFAULT 0,
    completion_tokens INT NOT NULL DEFAULT 0,
    latency_ms INT NOT NULL DEFAULT 0,
    success TINYINT NOT NULL DEFAULT 1,
    error_message TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_ai_call_match_agent_created (match_id, agent_id, created_at)
);

INSERT INTO admin_user (
    id,
    username,
    password_hash,
    nickname,
    status
) VALUES (
    1,
    'admin',
    '$2a$10$vfNXNEuQTZ.2xVDkd3tnqu5hvB/Kj9ad34sBO250fO1uXVgPV9WUW',
    '系统管理员',
    1
) ON DUPLICATE KEY UPDATE username = username;
