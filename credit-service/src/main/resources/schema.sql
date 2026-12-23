CREATE TABLE IF NOT EXISTS credit_application (reference VARCHAR(40) PRIMARY KEY, subject VARCHAR(160) NOT NULL, amount DECIMAL(19,2) NOT NULL, duration_months INT NOT NULL, status VARCHAR(16) NOT NULL, channel VARCHAR(16) NOT NULL, created_at TIMESTAMP WITH TIME ZONE NOT NULL, decided_at TIMESTAMP WITH TIME ZONE, decision_reason VARCHAR(1000));
CREATE INDEX IF NOT EXISTS idx_credit_owner_date ON credit_application(subject, created_at DESC);
ALTER TABLE credit_application ADD COLUMN IF NOT EXISTS telegram_update_id BIGINT UNIQUE;
CREATE TABLE IF NOT EXISTS credit_outbox (
  id UUID PRIMARY KEY,
  reference VARCHAR(40) NOT NULL,
  payload VARCHAR(2048) NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
