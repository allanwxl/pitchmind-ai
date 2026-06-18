ALTER TABLE ai_provider
    ADD COLUMN key_rotated_at DATETIME NULL AFTER api_key_encrypted;

ALTER TABLE search_provider
    ADD COLUMN key_rotated_at DATETIME NULL AFTER api_key_encrypted;

ALTER TABLE data_source
    ADD COLUMN key_rotated_at DATETIME NULL AFTER api_key_encrypted;
