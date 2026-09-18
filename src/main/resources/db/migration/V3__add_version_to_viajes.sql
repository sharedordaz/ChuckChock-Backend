-- Add optimistic locking version column to viajes
ALTER TABLE viajes ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
