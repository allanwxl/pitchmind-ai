CREATE TABLE IF NOT EXISTS crawler_job (
    id BIGINT PRIMARY KEY,
    job_code VARCHAR(64) NOT NULL,
    job_name VARCHAR(128) NOT NULL,
    job_type VARCHAR(32) NOT NULL,
    data_source_id BIGINT,
    search_provider_id BIGINT,
    cron_expression VARCHAR(64),
    enabled TINYINT NOT NULL DEFAULT 1,
    priority INT NOT NULL DEFAULT 100,
    timeout_seconds INT NOT NULL DEFAULT 60,
    max_retry INT NOT NULL DEFAULT 2,
    params_json LONGTEXT,
    remark VARCHAR(255),
    last_run_at DATETIME NULL,
    last_run_status VARCHAR(32),
    last_run_id BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_crawler_job_code (job_code),
    INDEX idx_crawler_job_type_enabled (job_type, enabled, priority)
);

CREATE TABLE IF NOT EXISTS crawler_job_run (
    id BIGINT PRIMARY KEY,
    job_id BIGINT NOT NULL,
    job_code VARCHAR(64) NOT NULL,
    trigger_type VARCHAR(32) NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NULL,
    duration_ms INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'running',
    retry_count INT NOT NULL DEFAULT 0,
    success_count INT NOT NULL DEFAULT 0,
    failure_count INT NOT NULL DEFAULT 0,
    message TEXT,
    error_message TEXT,
    trace_id VARCHAR(128),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_crawler_job_run_job (job_id, start_time),
    INDEX idx_crawler_job_run_status (status, start_time)
);

INSERT INTO crawler_job (id, job_code, job_name, job_type, data_source_id, cron_expression, enabled, priority, timeout_seconds, max_retry, params_json, remark, last_run_status)
VALUES
    (1, 'INTERNAL_MATCH_DAILY', '内置示例赛程采集', 'match', NULL, '0 0 8 * * *', 1, 100, 60, 2, '{"daysAhead": 7, "league": "Premier League"}', '阶段 D 默认任务：通过内置示例数据源模拟赛程采集', NULL),
    (2, 'INTERNAL_ODDS_REFRESH', '内置赔率刷新', 'odds', NULL, '0 0 */2 * * *', 1, 100, 60, 2, '{"oddsTypes": ["win_draw_win", "handicap", "over_under"]}', '阶段 D 默认任务：为最近 7 天的比赛刷新胜平负/让球/大小球', NULL),
    (3, 'INTERNAL_NEWS_REFRESH', '内置新闻刷新', 'news', NULL, '0 0 */3 * * *', 1, 100, 60, 2, '{"limit": 8, "scope": "upcoming"}', '阶段 D 默认任务：基于搜索服务拉取最近比赛新闻', NULL)
ON DUPLICATE KEY UPDATE job_name = VALUES(job_name);

INSERT INTO admin_permission (
    id,
    permission_code,
    permission_name,
    permission_type,
    parent_id,
    route_path,
    api_pattern,
    sort_order,
    status
) VALUES (
    12,
    'crawler:manage',
    '采集任务',
    'menu',
    NULL,
    '/admin/crawler-jobs',
    '/admin/crawler/**',
    105,
    1
) ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name), api_pattern = VALUES(api_pattern);

INSERT INTO admin_role_permission (id, role_id, permission_id)
VALUES (12, 1, 12)
ON DUPLICATE KEY UPDATE role_id = role_id;
