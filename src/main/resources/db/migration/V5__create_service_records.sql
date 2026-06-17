CREATE TABLE service_records (
    id              BIGSERIAL PRIMARY KEY,
    vehicle_id      BIGINT         NOT NULL REFERENCES vehicles (id) ON DELETE CASCADE,
    technician_id   BIGINT REFERENCES technicians (id) ON DELETE SET NULL,
    service_type_id BIGINT         NOT NULL REFERENCES service_types (id),
    status          VARCHAR(20)    NOT NULL DEFAULT 'SCHEDULED',
    diagnosis       VARCHAR(2000),
    resolution      VARCHAR(2000),
    scheduled_date  DATE           NOT NULL,
    started_at      TIMESTAMP,
    completed_at    TIMESTAMP,
    labor_cost      DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    parts_cost      DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_cost      DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    notes           VARCHAR(1000),
    created_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP
);

CREATE TABLE service_items (
    id                BIGSERIAL PRIMARY KEY,
    service_record_id BIGINT         NOT NULL REFERENCES service_records (id) ON DELETE CASCADE,
    name              VARCHAR(200)   NOT NULL,
    description       VARCHAR(500),
    item_type         VARCHAR(20)    NOT NULL,
    quantity          INTEGER        NOT NULL DEFAULT 1,
    unit_price        DECIMAL(10, 2) NOT NULL,
    total_price       DECIMAL(10, 2) NOT NULL
);

CREATE INDEX idx_service_records_vehicle ON service_records (vehicle_id);
CREATE INDEX idx_service_records_technician ON service_records (technician_id);
CREATE INDEX idx_service_records_status ON service_records (status);
