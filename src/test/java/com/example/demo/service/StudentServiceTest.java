package com.example.demo.service;

import com.example.demo.dto.StudentRequest;
import com.example.demo.entity.Student;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private static Student student(Long id, String roll) {
        var s = new Student();
        s.setId(id);
        s.setFirstName("Ada");
        s.setLastName("Lovelace");
        s.setRollNumber(roll);
        s.setActive(true);
        return s;
    }

    @Test
    void createPersistsWhenRollNumberIsUnique() {
        when(studentRepository.existsByRollNumber("R-1")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        var response = studentService.create(new StudentRequest("Ada", "Lovelace", "R-1"));

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.rollNumber()).isEqualTo("R-1");
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void createRejectsDuplicateRollNumber() {
        when(studentRepository.existsByRollNumber("R-1")).thenReturn(true);

        assertThatThrownBy(() -> studentService.create(new StudentRequest("Ada", "Lovelace", "R-1")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(studentRepository, never()).save(any());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateChangesFieldsAndKeepsSameRollWithoutUniquenessCheck() {
        var existing = student(1L, "R-1");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));

        var response = studentService.update(1L, new StudentRequest("Grace", "Hopper", "R-1"));

        assertThat(response.firstName()).isEqualTo("Grace");
        assertThat(response.lastName()).isEqualTo("Hopper");
        verify(studentRepository, never()).existsByRollNumber(any());
    }

    @Test
    void updateRejectsWhenNewRollNumberBelongsToAnother() {
        var existing = student(1L, "R-1");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.existsByRollNumber("R-2")).thenReturn(true);

        assertThatThrownBy(() -> studentService.update(1L, new StudentRequest("Ada", "Lovelace", "R-2")))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void deactivateSetsActiveFalse() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student(1L, "R-1")));

        var response = studentService.deactivate(1L);

        assertThat(response.active()).isFalse();
    }

    @Test
    void searchDelegatesToRepository() {
        when(studentRepository.search("ada", true)).thenReturn(List.of(student(1L, "R-1")));

        var results = studentService.search("ada", true);

        assertThat(results).hasSize(1);
    }

    @Test
    void searchBlankTermBecomesNull() {
        when(studentRepository.search(null, null)).thenReturn(List.of());

        studentService.search("   ", null);

        verify(studentRepository).search(null, null);
    }
}
