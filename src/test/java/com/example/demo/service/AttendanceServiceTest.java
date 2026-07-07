package com.example.demo.service;

import com.example.demo.dto.AttendanceMarkRequest;
import com.example.demo.dto.AttendanceMarkRequest.Entry;
import com.example.demo.entity.AttendanceRecord;
import com.example.demo.entity.AttendanceStatus;
import com.example.demo.entity.ClassSection;
import com.example.demo.entity.Student;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.repository.AttendanceRecordRepository;
import com.example.demo.repository.ClassSectionRepository;
import com.example.demo.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceRecordRepository attendanceRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ClassSectionRepository classSectionRepository;

    @InjectMocks
    private AttendanceService attendanceService;

    private static final LocalDate TODAY = LocalDate.now();

    private static ClassSection section(Long id) {
        var s = new ClassSection();
        s.setId(id);
        s.setName("Grade 6 - A");
        s.setAcademicYear("2025-2026");
        return s;
    }

    private static Student student(Long id) {
        var s = new Student();
        s.setId(id);
        s.setFirstName("First" + id);
        s.setLastName("Last" + id);
        s.setRollNumber("R-" + id);
        s.setActive(true);
        return s;
    }

    @Test
    void getSheetReturnsNullStatusForUnmarkedStudents() {
        var s10 = student(10L);
        var s11 = student(11L);
        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section(1L)));
        when(studentRepository.findByClassSectionIdOrderByLastNameAscFirstNameAsc(1L))
                .thenReturn(List.of(s10, s11));
        var marked = new AttendanceRecord();
        marked.setStudent(s10);
        marked.setStatus(AttendanceStatus.PRESENT);
        marked.setAttendanceDate(TODAY);
        when(attendanceRepository.findByStudent_ClassSectionIdAndAttendanceDate(1L, TODAY))
                .thenReturn(List.of(marked));

        var sheet = attendanceService.getSheet(1L, TODAY);

        assertThat(sheet.rows()).hasSize(2);
        assertThat(sheet.rows().get(0).status()).isEqualTo(AttendanceStatus.PRESENT);
        assertThat(sheet.rows().get(1).status()).isNull();
    }

    @Test
    void markCreatesRecordsForToday() {
        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section(1L)));
        var s10 = student(10L);
        when(studentRepository.findByClassSectionIdOrderByLastNameAscFirstNameAsc(1L))
                .thenReturn(List.of(s10));
        when(attendanceRepository.existsByStudentIdAndAttendanceDate(10L, TODAY)).thenReturn(false);
        when(studentRepository.getReferenceById(10L)).thenReturn(s10);
        when(attendanceRepository.saveAll(anyList())).thenAnswer(inv -> {
            List<AttendanceRecord> records = inv.getArgument(0);
            long id = 100L;
            for (var r : records) {
                r.setId(id++);
            }
            return records;
        });

        var request = new AttendanceMarkRequest(1L, TODAY, List.of(new Entry(10L, AttendanceStatus.PRESENT)));
        var result = attendanceService.mark(request);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).status()).isEqualTo(AttendanceStatus.PRESENT);
        assertThat(result.get(0).studentId()).isEqualTo(10L);
    }

    @Test
    void markRejectsNonCurrentDate() {
        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section(1L)));

        var request = new AttendanceMarkRequest(
                1L, TODAY.minusDays(1), List.of(new Entry(10L, AttendanceStatus.PRESENT)));

        assertThatThrownBy(() -> attendanceService.mark(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void markRejectsStudentNotInSection() {
        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section(1L)));
        when(studentRepository.findByClassSectionIdOrderByLastNameAscFirstNameAsc(1L))
                .thenReturn(List.of(student(10L)));

        var request = new AttendanceMarkRequest(1L, TODAY, List.of(new Entry(999L, AttendanceStatus.PRESENT)));

        assertThatThrownBy(() -> attendanceService.mark(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void markRejectsDuplicate() {
        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section(1L)));
        when(studentRepository.findByClassSectionIdOrderByLastNameAscFirstNameAsc(1L))
                .thenReturn(List.of(student(10L)));
        when(attendanceRepository.existsByStudentIdAndAttendanceDate(10L, TODAY)).thenReturn(true);

        var request = new AttendanceMarkRequest(1L, TODAY, List.of(new Entry(10L, AttendanceStatus.PRESENT)));

        assertThatThrownBy(() -> attendanceService.mark(request))
                .isInstanceOf(DuplicateResourceException.class);
    }
}
