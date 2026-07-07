package com.example.demo.dto;

import com.example.demo.entity.Student;

/**
 * Maps between the {@link Student} entity and its request/response DTOs so the
 * entity never leaves the service layer.
 */
public final class StudentMapper {

    private StudentMapper() {}

    public static Student toEntity(StudentRequest request) {
        var student = new Student();
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setRollNumber(request.rollNumber());
        return student;
    }

    public static StudentResponse toResponse(Student student) {
        var section = student.getClassSection();
        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getRollNumber(),
                student.isActive(),
                section != null ? section.getId() : null,
                section != null ? section.getName() : null
        );
    }
}
