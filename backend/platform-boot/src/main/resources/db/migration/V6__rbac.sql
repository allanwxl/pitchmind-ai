CREATE TABLE IF NOT EXISTS admin_role (
    id BIGINT PRIMARY KEY,
    role_code VARCHAR(64) NOT NULL,
    role_name VARCHAR(64) NOT NULL,
    description VARCHAR(255),
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_admin_role_code (role_code)
);

CREATE TABLE IF NOT EXISTS admin_permission (
    id BIGINT PRIMARY KEY,
    permission_code VARCHAR(128) NOT NULL,
    permission_name VARCHAR(64) NOT NULL,
    permission_type VARCHAR(32) NOT NULL,
    parent_id BIGINT,
    route_path VARCHAR(128),
    api_pattern VARCHAR(255),
    sort_order INT NOT NULL DEFAULT 100,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_admin_permission_code (permission_code),
    INDEX idx_admin_permission_parent_sort (parent_id, sort_order)
);

CREATE TABLE IF NOT EXISTS admin_user_role (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_admin_user_role (user_id, role_id),
    INDEX idx_admin_user_role_user (user_id),
    INDEX idx_admin_user_role_role (role_id)
);

CREATE TABLE IF NOT EXISTS admin_role_permission (
    id BIGINT PRIMARY KEY,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_admin_role_permission (role_id, permission_id),
    INDEX idx_admin_role_permission_role (role_id),
    INDEX idx_admin_role_permission_permission (permission_id)
);

INSERT INTO admin_role (id, role_code, role_name, description, status)
VALUES (1, 'super_admin', '超级管理员', '拥有全部后台权限', 1)
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name);

INSERT INTO admin_permission (id, permission_code, permission_name, permission_type, parent_id, route_path, api_pattern, sort_order, status)
VALUES
    (1, 'dashboard:view', '运营总览', 'menu', NULL, '/admin/overview', NULL, 10, 1),
    (2, 'provider:ai:manage', 'AI 服务商', 'menu', NULL, '/admin/ai-providers', '/admin/ai/providers/**', 20, 1),
    (3, 'provider:search:manage', '搜索服务商', 'menu', NULL, '/admin/search-providers', '/admin/search/providers/**', 30, 1),
    (4, 'datasource:manage', '数据源', 'menu', NULL, '/admin/data-sources', '/admin/data-sources/**', 40, 1),
    (5, 'agent:manage', '智能体', 'menu', NULL, '/admin/agents', '/admin/agents/**', 50, 1),
    (6, 'template:manage', '分析模板', 'menu', NULL, '/admin/analysis-templates', '/admin/analysis/templates/**', 60, 1),
    (7, 'match:manage', '比赛与赔率', 'menu', NULL, '/admin/matches', '/admin/matches/**', 70, 1),
    (8, 'report:review', '分析报告', 'menu', NULL, '/admin/reports', '/admin/reports/**', 80, 1),
    (9, 'log:view', '日志查看', 'menu', NULL, '/admin/operation-logs', '/admin/logs/**', 90, 1),
    (10, 'rbac:manage', '权限管理', 'menu', NULL, '/admin/rbac', '/admin/rbac/**', 100, 1)
ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name), route_path = VALUES(route_path), api_pattern = VALUES(api_pattern);

INSERT INTO admin_role_permission (id, role_id, permission_id)
VALUES
    (1, 1, 1),
    (2, 1, 2),
    (3, 1, 3),
    (4, 1, 4),
    (5, 1, 5),
    (6, 1, 6),
    (7, 1, 7),
    (8, 1, 8),
    (9, 1, 9),
    (10, 1, 10)
ON DUPLICATE KEY UPDATE role_id = role_id;

INSERT INTO admin_user_role (id, user_id, role_id)
VALUES (1, 1, 1)
ON DUPLICATE KEY UPDATE user_id = user_id;
