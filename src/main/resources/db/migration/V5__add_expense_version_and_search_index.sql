ALTER TABLE expenses ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE expenses ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT now();

CREATE INDEX idx_expenses_group_date ON expenses (group_id, expense_date DESC, id DESC);
DROP INDEX idx_expenses_group;
