CREATE TABLE IF NOT EXISTS prediction_result (
    id BIGINT PRIMARY KEY,
    report_id BIGINT NOT NULL,
    match_id BIGINT NOT NULL,
    agent_id BIGINT,
    prediction_direction VARCHAR(16),
    home_win_probability DECIMAL(5,2),
    draw_probability DECIMAL(5,2),
    away_win_probability DECIMAL(5,2),
    predicted_score VARCHAR(16),
    confidence_score INT,
    risk_level VARCHAR(32),
    status VARCHAR(16) NOT NULL DEFAULT 'pending',
    actual_score VARCHAR(16),
    match_result VARCHAR(16),
    win_draw_win_hit TINYINT,
    score_hit TINYINT,
    handicap_hit TINYINT,
    over_under_hit TINYINT,
    any_hit TINYINT,
    evaluated_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_prediction_result_report (report_id),
    INDEX idx_prediction_result_match (match_id),
    INDEX idx_prediction_result_agent (agent_id),
    INDEX idx_prediction_result_status (status, evaluated_at)
);

ALTER TABLE football_match
    ADD COLUMN final_score VARCHAR(16) NULL AFTER away_score,
    ADD COLUMN match_result VARCHAR(16) NULL AFTER final_score,
    ADD COLUMN result_source VARCHAR(32) NULL AFTER match_result,
    ADD COLUMN result_recorded_at DATETIME NULL AFTER result_source;

CREATE INDEX idx_match_result_recorded ON football_match (match_result, result_recorded_at);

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
    13,
    'match:result:manage',
    '赛果录入',
    'api',
    NULL,
    '/admin/matches',
    '/admin/matches/*/result',
    115,
    1
) ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name), api_pattern = VALUES(api_pattern);

INSERT INTO admin_role_permission (id, role_id, permission_id)
VALUES (13, 1, 13)
ON DUPLICATE KEY UPDATE role_id = role_id;
