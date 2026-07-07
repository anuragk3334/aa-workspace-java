package com.example.demo.service;

import com.example.demo.dto.AttendanceMarkRequest;
import com.example.demo.dto.AttendanceRecordResponse;
import com.example.demo.dto.AttendanceSheetResponse;
import com.example.demo.entity.AttendanceRecord;
import com.example.demo.entity.AttendanceStatus;
import com.example.demo.entity.ClassSection;
import com.example.demo.entity.Student;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.AttendanceRecordRepository;
import com.example.demo.repository.ClassSectionRepository;
import com.example.demo.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRecordRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final ClassSectionRepository classSectionRepository;

    @Transactional(readOnly = true)
    public AttendanceSheetResponse getSheet(Long classSectionId, LocalDate date) {
        requireSection(classSectionId);
        var students = studentRepository.findByClassSectionIdOrderByLastNameAscFirstNameAsc(classSectionId);
        Map<Long, AttendanceStatus> statusByStudent = attendanceRepository
                .findByStudent_ClassSectionIdAndAttendanceDate(classSectionId, date).stream()
                .collect(Collectors.toMap(r -> r.getStudent().getId(), AttendanceRecord::getStatus));

        var rows = students.stream()
                .map(s -> new AttendanceSheetResponse.Row(
                        s.getId(), s.getFirstName(), s.getLastName(), s.getRollNumber(),
                        statusByStudent.get(s.getId())))
                .toList();
        return new AttendanceSheetResponse(classSectionId, date, rows);
    }

    @Transactional
    public List<AttendanceRecordResponse> mark(AttendanceMarkRequest request) {
        var section = requireSection(request.classSectionId());
        if (!request.date().isEqual(LocalDate.now())) {
            throw new BusinessRuleException("Attendance can only be marked for the current date");
        }

        Set<Long> sectionStudentIds = studentRepository
                .findByClassSectionIdOrderByLastNameAscFirstNameAsc(section.getId()).stream()
                .map(Student::getId)
                .collect(Collectors.toSet());

        var records = request.entries().stream()
                .map(entry -> toNewRecord(entry, request.date(), section, sectionStudentIds))
                .toList();

        return attendanceRepository.saveAll(records).stream().map(this::toResponse).toList();
    }

    private AttendanceRecord toNewRecord(
            AttendanceMarkRequest.Entry entry,
            LocalDate date,
            ClassSection section,
            Set<Long> sectionStudentIds) {
        if (!sectionStudentIds.contains(entry.studentId())) {
            throw new BusinessRuleException(
                    "Student %s is not in class section %s".formatted(entry.studentId(), section.getId()));
        }
        if (attendanceRepository.existsByStudentIdAndAttendanceDate(entry.studentId(), date)) {
            throw new DuplicateResourceException(
                    "Attendance already marked for student %s on %s".formatted(entry.studentId(), date));
        }
        var record = new AttendanceRecord();
        record.setStudent(studentRepository.getReferenceById(entry.studentId()));
        record.setAttendanceDate(date);
        record.setStatus(entry.status());
        record.setMarkedAt(OffsetDateTime.now());
        return record;
    }

    private AttendanceRecordResponse toResponse(AttendanceRecord record) {
        return new AttendanceRecordResponse(
                record.getId(),
                record.getStudent().getId(),
                record.getAttendanceDate(),
                record.getStatus(),
                record.getMarkedAt());
    }

    private ClassSection requireSection(Long id) {
        return classSectionRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("ClassSection", id));
    }
}
