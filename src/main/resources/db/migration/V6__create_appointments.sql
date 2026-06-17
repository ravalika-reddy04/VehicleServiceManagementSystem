CREATE TABLE appointments (
    id                          BIGSERIAL PRIMARY KEY,
    vehicle_id                  BIGINT      NOT NULL REFERENCES vehicles (id) ON DELETE CASCADE,
    service_type_id             BIGINT      NOT NULL REFERENCES service_types (id),
    scheduled_date_time         TIMESTAMP   NOT NULL,
    estimated_duration_minutes  INTEGER     NOT NULL,
    status                      VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    notes                       VARCHAR(1000),
    created_at                  TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMP
);

CREATE INDEX idx_appointments_vehicle ON appointments (vehicle_id);
CREATE INDEX idx_appointments_status ON appointments (status);
CREATE INDEX idx_appointments_datetime ON appointments (scheduled_date_time);
