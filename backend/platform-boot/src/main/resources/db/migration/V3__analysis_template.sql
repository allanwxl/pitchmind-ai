CREATE TABLE IF NOT EXISTS analysis_template (
    id BIGINT PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    template_type VARCHAR(32) NOT NULL,
    scene VARCHAR(64) NOT NULL,
    title VARCHAR(128) NOT NULL,
    content LONGTEXT NOT NULL,
    variables_json TEXT,
    output_format VARCHAR(32) NOT NULL DEFAULT 'markdown',
    version INT NOT NULL DEFAULT 1,
    default_flag TINYINT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    remark VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_analysis_template_type_scene_status (template_type, scene, status),
    INDEX idx_analysis_template_default (template_type, scene, default_flag)
);
