ALTER TABLE ai_analysis_report
    ADD COLUMN structured_json LONGTEXT NULL AFTER report_content,
    ADD COLUMN prediction_direction VARCHAR(16) NULL AFTER predicted_score,
    ADD COLUMN recommendation VARCHAR(64) NULL AFTER prediction_direction,
    ADD COLUMN key_factors TEXT NULL AFTER recommendation,
    ADD COLUMN reject_reason VARCHAR(255) NULL AFTER compliance_status,
    ADD COLUMN compliance_detail_json LONGTEXT NULL AFTER reject_reason,
    ADD COLUMN human_confirmed TINYINT NOT NULL DEFAULT 0 AFTER compliance_detail_json,
    ADD COLUMN review_requested_at DATETIME NULL AFTER human_confirmed,
    ADD COLUMN reviewed_at DATETIME NULL AFTER review_requested_at;

CREATE INDEX idx_report_status_match ON ai_analysis_report (status, match_id);
CREATE INDEX idx_report_match_published ON ai_analysis_report (match_id, published_at);
