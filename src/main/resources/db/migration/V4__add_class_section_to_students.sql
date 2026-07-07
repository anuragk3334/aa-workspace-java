-- F3: assign students to a class section (nullable — a student may be unassigned).
ALTER TABLE students
    ADD COLUMN class_section_id BIGINT REFERENCES class_sections (id);

CREATE INDEX idx_students_class_section ON students (class_section_id);
