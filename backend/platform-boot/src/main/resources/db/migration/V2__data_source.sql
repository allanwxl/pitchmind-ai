CREATE TABLE IF NOT EXISTS data_source (
    id BIGINT PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    source_type VARCHAR(32) NOT NULL,
    api_url VARCHAR(255),
    api_key_encrypted TEXT,
    auth_type VARCHAR(32) NOT NULL DEFAULT 'none',
    request_method VARCHAR(16) NOT NULL DEFAULT 'GET',
    headers_json TEXT,
    params_json TEXT,
    rate_limit_per_minute INT NOT NULL DEFAULT 60,
    priority INT NOT NULL DEFAULT 100,
    status TINYINT NOT NULL DEFAULT 1,
    remark VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_data_source_type_status_priority (source_type, status, priority)
);
