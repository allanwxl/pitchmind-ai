CREATE TABLE IF NOT EXISTS football_league (
    id BIGINT PRIMARY KEY,
    country VARCHAR(64),
    name VARCHAR(128) NOT NULL,
    level_name VARCHAR(64),
    season VARCHAR(32),
    logo_url VARCHAR(512),
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_league_country_name_season (country, name, season)
);

CREATE TABLE IF NOT EXISTS football_team (
    id BIGINT PRIMARY KEY,
    league_id BIGINT,
    name VARCHAR(128) NOT NULL,
    short_name VARCHAR(64),
    country VARCHAR(64),
    city VARCHAR(64),
    logo_url VARCHAR(512),
    ranking INT,
    points INT,
    form_text VARCHAR(64),
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_team_league_ranking (league_id, ranking),
    INDEX idx_team_name_country (name, country)
);

ALTER TABLE football_match
    ADD COLUMN league_id BIGINT NULL AFTER external_id,
    ADD COLUMN home_team_id BIGINT NULL AFTER match_time,
    ADD COLUMN away_team_id BIGINT NULL AFTER home_team_id;

CREATE INDEX idx_match_teams_time ON football_match (home_team_id, away_team_id, match_time);

CREATE TABLE IF NOT EXISTS football_player (
    id BIGINT PRIMARY KEY,
    team_id BIGINT NOT NULL,
    name VARCHAR(128) NOT NULL,
    position VARCHAR(32),
    shirt_number INT,
    nationality VARCHAR(64),
    status VARCHAR(32) NOT NULL DEFAULT 'active',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_player_team_status (team_id, status)
);

CREATE TABLE IF NOT EXISTS player_injury (
    id BIGINT PRIMARY KEY,
    match_id BIGINT NOT NULL,
    team_id BIGINT,
    player_id BIGINT,
    player_name VARCHAR(128) NOT NULL,
    reason VARCHAR(255),
    impact_level VARCHAR(32),
    expected_return_at DATETIME NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'out',
    source VARCHAR(64),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_injury_match_team (match_id, team_id),
    INDEX idx_injury_player (player_id)
);

CREATE TABLE IF NOT EXISTS head_to_head_record (
    id BIGINT PRIMARY KEY,
    home_team_id BIGINT,
    away_team_id BIGINT,
    home_team VARCHAR(128) NOT NULL,
    away_team VARCHAR(128) NOT NULL,
    league_name VARCHAR(128),
    match_time DATETIME NOT NULL,
    home_score INT,
    away_score INT,
    result VARCHAR(32),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_h2h_teams_time (home_team_id, away_team_id, match_time),
    INDEX idx_h2h_names_time (home_team, away_team, match_time)
);

CREATE TABLE IF NOT EXISTS team_recent_form (
    id BIGINT PRIMARY KEY,
    team_id BIGINT,
    team_name VARCHAR(128) NOT NULL,
    league_name VARCHAR(128),
    match_time DATETIME NOT NULL,
    opponent_name VARCHAR(128) NOT NULL,
    home_away VARCHAR(16),
    goals_for INT,
    goals_against INT,
    result VARCHAR(16),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_recent_form_team_time (team_id, match_time),
    INDEX idx_recent_form_name_time (team_name, match_time)
);

ALTER TABLE match_news
    ADD COLUMN team_id BIGINT NULL AFTER match_id,
    ADD COLUMN sentiment VARCHAR(32) AFTER summary,
    ADD COLUMN impact_level VARCHAR(32) AFTER sentiment,
    ADD COLUMN keywords VARCHAR(255) AFTER impact_level;

ALTER TABLE match_odds
    ADD COLUMN market_name VARCHAR(64) AFTER odds_type,
    ADD COLUMN home_line DECIMAL(6,2) AFTER away_win,
    ADD COLUMN away_line DECIMAL(6,2) AFTER home_line,
    ADD COLUMN over_odds DECIMAL(8,3) AFTER over_under_line,
    ADD COLUMN under_odds DECIMAL(8,3) AFTER over_odds,
    ADD COLUMN change_direction VARCHAR(32) AFTER source;

CREATE INDEX idx_odds_match_type_source_time ON match_odds (match_id, odds_type, source, collect_time);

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
    11,
    'match:data:manage',
    '赛事资料管理',
    'api',
    NULL,
    '/admin/match-data',
    '/admin/match-data/**',
    110,
    1
) ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name), api_pattern = VALUES(api_pattern);

INSERT INTO admin_role_permission (id, role_id, permission_id)
VALUES (11, 1, 11)
ON DUPLICATE KEY UPDATE role_id = role_id;
