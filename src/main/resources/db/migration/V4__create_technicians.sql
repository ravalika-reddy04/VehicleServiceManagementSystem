CREATE TABLE technicians (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT    NOT NULL UNIQUE REFERENCES users (id) ON DELETE CASCADE,
    specializations VARCHAR(500),
    available       BOOLEAN   NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP
);
