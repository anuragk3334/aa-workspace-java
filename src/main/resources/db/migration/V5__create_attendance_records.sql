-- F4: daily attendance marking.
CREATE TABLE attendance_records (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id           BIGINT      NOT NULL REFERENCES students (id),
    attendance_date      DATE        NOT NULL,
    status               VARCHAR(20) NOT NULL,
    marked_by_teacher_id BIGINT,
    marked_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- At most one record per student per day; F5 upserts on this key.
    CONSTRAINT uq_attendance_student_date UNIQUE (student_id, attendance_date)
);

-- Reports and dashboards filter heavily by date.
CREATE INDEX idx_attendance_date ON attendance_records (attendance_date);
