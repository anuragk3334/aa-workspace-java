package com.example.demo.service;

import com.example.demo.dto.StudentMapper;
import com.example.demo.dto.StudentRequest;
import com.example.demo.dto.StudentResponse;
import com.example.demo.entity.Student;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    @Transactional(readOnly = true)
    public List<StudentResponse> search(String search, Boolean active) {
        var term = (search == null || search.isBlank()) ? null : search.trim();
        return studentRepository.search(term, active).stream()
                .map(StudentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id) {
        return StudentMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        requireUniqueRollNumber(request.rollNumber());
        var saved = studentRepository.save(StudentMapper.toEntity(request));
        return StudentMapper.toResponse(saved);
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        var student = findOrThrow(id);
        if (!student.getRollNumber().equals(request.rollNumber())) {
            requireUniqueRollNumber(request.rollNumber());
        }
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setRollNumber(request.rollNumber());
        return StudentMapper.toResponse(student);
    }

    @Transactional
    public StudentResponse deactivate(Long id) {
        return setActive(id, false);
    }

    @Transactional
    public StudentResponse activate(Long id) {
        return setActive(id, true);
    }

    private StudentResponse setActive(Long id, boolean active) {
        var student = findOrThrow(id);
        student.setActive(active);
        return StudentMapper.toResponse(student);
    }

    private void requireUniqueRollNumber(String rollNumber) {
        if (studentRepository.existsByRollNumber(rollNumber)) {
            throw new DuplicateResourceException(
                    "Student already exists with roll number %s".formatted(rollNumber));
        }
    }

    private Student findOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Student", id));
    }
}
