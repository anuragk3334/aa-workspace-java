package com.example.demo.dto;

import com.example.demo.entity.ClassSection;

public final class ClassSectionMapper {

    private ClassSectionMapper() {}

    public static ClassSection toEntity(ClassSectionRequest request) {
        var section = new ClassSection();
        section.setName(request.name());
        section.setAcademicYear(request.academicYear());
        return section;
    }

    public static ClassSectionResponse toResponse(ClassSection section, long studentCount) {
        return new ClassSectionResponse(
                section.getId(),
                section.getName(),
                section.getAcademicYear(),
                studentCount
        );
    }
}
