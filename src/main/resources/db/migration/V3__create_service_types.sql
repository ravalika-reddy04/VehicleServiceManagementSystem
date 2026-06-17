CREATE TABLE service_types (
    id                          BIGSERIAL PRIMARY KEY,
    name                        VARCHAR(100)   NOT NULL UNIQUE,
    description                 VARCHAR(500),
    estimated_duration_minutes  INTEGER        NOT NULL,
    base_price                  DECIMAL(10, 2) NOT NULL,
    active                      BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at                  TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMP
);
