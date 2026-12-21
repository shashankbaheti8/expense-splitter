CREATE TABLE settlements (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_id   BIGINT        NOT NULL REFERENCES expense_groups (id),
    paid_by    BIGINT        NOT NULL REFERENCES users (id),
    paid_to    BIGINT        NOT NULL REFERENCES users (id),
    amount     NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    request_id UUID          NOT NULL,
    created_at TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CHECK (paid_by <> paid_to),
    UNIQUE (group_id, request_id)
);
