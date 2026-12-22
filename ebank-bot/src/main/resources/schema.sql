CREATE TABLE IF NOT EXISTS credit_application (reference VARCHAR(40) PRIMARY KEY, subject VARCHAR(160) NOT NULL, amount DECIMAL(19,2) NOT NULL, duration_months INT NOT NULL, status VARCHAR(16) NOT NULL, channel VARCHAR(16) NOT NULL, created_at TIMESTAMP WITH TIME ZONE NOT NULL, decided_at TIMESTAMP WITH TIME ZONE, decision_reason VARCHAR(1000));
CREATE INDEX IF NOT EXISTS idx_credit_owner_date ON credit_application(subject, created_at DESC);
CREATE TABLE IF NOT EXISTS bank_notification (id UUID PRIMARY KEY, subject VARCHAR(160) NOT NULL, reference VARCHAR(40) NOT NULL, decision VARCHAR(16) NOT NULL, message VARCHAR(1000) NOT NULL, created_at TIMESTAMP WITH TIME ZONE NOT NULL, read_at TIMESTAMP WITH TIME ZONE, CONSTRAINT uq_notification_decision UNIQUE(reference,decision));
CREATE INDEX IF NOT EXISTS idx_notification_owner_date ON bank_notification(subject, created_at DESC);
ALTER TABLE credit_application ADD COLUMN IF NOT EXISTS telegram_update_id BIGINT UNIQUE;
