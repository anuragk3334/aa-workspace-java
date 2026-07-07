package com.example.demo.service;

import com.example.demo.dto.ClassSectionMapper;
import com.example.demo.dto.ClassSectionRequest;
import com.example.demo.dto.ClassSectionResponse;
import com.example.demo.dto.StudentMapper;
import com.example.demo.dto.StudentResponse;
import com.example.demo.entity.ClassSection;
import com.example.demo.entity.Student;
import com.example.demo.exception.ConflictException;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ClassSectionRepository;
import com.example.demo.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassSectionService {

    private final ClassSectionRepository classSectionRepository;
    private final StudentRepository studentRepository;

    @Transactional(readOnly = true)
    public List<ClassSectionResponse> list(String academicYear) {
        var year = (academicYear == null || academicYear.isBlank()) ? null : academicYear.trim();
        var sections = (year == null)
                ? classSectionRepository.findAllByOrderByAcademicYearDescNameAsc()
                : classSectionRepository.findByAcademicYearOrderByNameAsc(year);
        return sections.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClassSectionResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public ClassSectionResponse create(ClassSectionRequest request) {
        requireUnique(request.name(), request.academicYear());
        var saved = classSectionRepository.save(ClassSectionMapper.toEntity(request));
        return toResponse(saved);
    }

    @Transactional
    public ClassSectionResponse update(Long id, ClassSectionRequest request) {
        var section = findOrThrow(id);
        var unchanged = section.getName().equals(request.name())
                && section.getAcademicYear().equals(request.academicYear());
        if (!unchanged) {
            requireUnique(request.name(), request.academicYear());
        }
        section.setName(request.name());
        section.setAcademicYear(request.academicYear());
        return toResponse(section);
    }

    @Transactional
    public void delete(Long id) {
        var section = findOrThrow(id);
        if (studentRepository.countByClassSectionId(id) > 0) {
            throw new ConflictException(
                    "Class section %s still has assigned students".formatted(id));
        }
        classSectionRepository.delete(section);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> listStudents(Long sectionId) {
        findOrThrow(sectionId);
        return studentRepository.findByClassSectionIdOrderByLastNameAscFirstNameAsc(sectionId).stream()
                .map(StudentMapper::toResponse)
                .toList();
    }

    @Transactional
    public void assignStudent(Long sectionId, Long studentId) {
        var section = findOrThrow(sectionId);
        findStudentOrThrow(studentId).setClassSection(section);
    }

    @Transactional
    public void removeStudent(Long sectionId, Long studentId) {
        findOrThrow(sectionId);
        var student = findStudentOrThrow(studentId);
        var current = student.getClassSection();
        if (current == null || !current.getId().equals(sectionId)) {
            throw new ResourceNotFoundException(
                    "Student %s is not assigned to class section %s".formatted(studentId, sectionId));
        }
        student.setClassSection(null);
    }

    private ClassSectionResponse toResponse(ClassSection section) {
        return ClassSectionMapper.toResponse(
                section, studentRepository.countByClassSectionId(section.getId()));
    }

    private void requireUnique(String name, String academicYear) {
        if (classSectionRepository.existsByNameAndAcademicYear(name, academicYear)) {
            throw new DuplicateResourceException(
                    "Class section '%s' already exists for %s".formatted(name, academicYear));
        }
    }

    private ClassSection findOrThrow(Long id) {
        return classSectionRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("ClassSection", id));
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Student", id));
    }
}
