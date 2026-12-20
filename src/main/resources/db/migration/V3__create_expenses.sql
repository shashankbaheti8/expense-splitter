CREATE TABLE expenses (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_id     BIGINT        NOT NULL REFERENCES expense_groups (id),
    description  VARCHAR(255)  NOT NULL,
    amount       NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    paid_by      BIGINT        NOT NULL REFERENCES users (id),
    split_type   VARCHAR(20)   NOT NULL CHECK (split_type IN ('EQUAL', 'EXACT', 'PERCENTAGE', 'SHARES')),
    expense_date DATE          NOT NULL,
    created_by   BIGINT        NOT NULL REFERENCES users (id),
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE expense_splits (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    expense_id  BIGINT        NOT NULL REFERENCES expenses (id) ON DELETE CASCADE,
    user_id     BIGINT        NOT NULL REFERENCES users (id),
    amount      NUMERIC(12,2) NOT NULL CHECK (amount >= 0),
    share_value NUMERIC(12,2),
    UNIQUE (expense_id, user_id)
);

CREATE INDEX idx_expenses_group ON expenses (group_id);
CREATE INDEX idx_expense_splits_user ON expense_splits (user_id);
