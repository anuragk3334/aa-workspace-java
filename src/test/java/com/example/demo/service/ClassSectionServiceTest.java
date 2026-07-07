package com.example.demo.service;

import com.example.demo.dto.ClassSectionRequest;
import com.example.demo.entity.ClassSection;
import com.example.demo.entity.Student;
import com.example.demo.exception.ConflictException;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ClassSectionRepository;
import com.example.demo.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClassSectionServiceTest {

    @Mock
    private ClassSectionRepository classSectionRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private ClassSectionService classSectionService;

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
        s.setFirstName("Ada");
        s.setLastName("Lovelace");
        s.setRollNumber("R-" + id);
        s.setActive(true);
        return s;
    }

    @Test
    void createPersistsWhenUnique() {
        when(classSectionRepository.existsByNameAndAcademicYear("Grade 6 - A", "2025-2026"))
                .thenReturn(false);
        when(classSectionRepository.save(any())).thenAnswer(inv -> {
            ClassSection c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });
        when(studentRepository.countByClassSectionId(1L)).thenReturn(0L);

        var response = classSectionService.create(new ClassSectionRequest("Grade 6 - A", "2025-2026"));

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.studentCount()).isZero();
    }

    @Test
    void createRejectsDuplicate() {
        when(classSectionRepository.existsByNameAndAcademicYear("Grade 6 - A", "2025-2026"))
                .thenReturn(true);

        assertThatThrownBy(() ->
                classSectionService.create(new ClassSectionRequest("Grade 6 - A", "2025-2026")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(classSectionRepository, never()).save(any());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(classSectionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> classSectionService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteBlockedWhenStudentsAssigned() {
        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section(1L)));
        when(studentRepository.countByClassSectionId(1L)).thenReturn(3L);

        assertThatThrownBy(() -> classSectionService.delete(1L))
                .isInstanceOf(ConflictException.class);
        verify(classSectionRepository, never()).delete(any());
    }

    @Test
    void deleteSucceedsWhenEmpty() {
        var section = section(1L);
        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section));
        when(studentRepository.countByClassSectionId(1L)).thenReturn(0L);

        classSectionService.delete(1L);

        verify(classSectionRepository).delete(section);
    }

    @Test
    void assignStudentSetsSection() {
        var section = section(1L);
        var student = student(10L);
        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section));
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));

        classSectionService.assignStudent(1L, 10L);

        assertThat(student.getClassSection()).isEqualTo(section);
    }

    @Test
    void removeStudentClearsSection() {
        var section = section(1L);
        var student = student(10L);
        student.setClassSection(section);
        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section));
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));

        classSectionService.removeStudent(1L, 10L);

        assertThat(student.getClassSection()).isNull();
    }

    @Test
    void removeStudentThrowsWhenNotInSection() {
        when(classSectionRepository.findById(1L)).thenReturn(Optional.of(section(1L)));
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student(10L)));

        assertThatThrownBy(() -> classSectionService.removeStudent(1L, 10L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void listStudentsThrowsWhenSectionMissing() {
        when(classSectionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> classSectionService.listStudents(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
