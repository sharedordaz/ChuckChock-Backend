-- Ensure optimistic locking version column exists (also present in V1 for fresh databases)
ALTER TABLE viajes ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
