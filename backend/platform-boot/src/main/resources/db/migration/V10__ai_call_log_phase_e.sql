ALTER TABLE ai_call_log
    ADD COLUMN model_name VARCHAR(128) NULL AFTER provider_id,
    ADD COLUMN unit_price DECIMAL(10,6) NULL AFTER completion_tokens,
    ADD COLUMN estimated_cost DECIMAL(10,4) NULL AFTER unit_price,
    ADD COLUMN retry_count INT NOT NULL DEFAULT 0 AFTER estimated_cost,
    ADD COLUMN retriable TINYINT NULL AFTER retry_count;

CREATE INDEX idx_ai_call_provider_created ON ai_call_log (provider_id, created_at);
CREATE INDEX idx_ai_call_agent_created ON ai_call_log (agent_id, created_at);
