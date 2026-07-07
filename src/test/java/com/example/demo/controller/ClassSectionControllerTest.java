package com.example.demo.controller;

import com.example.demo.dto.ClassSectionResponse;
import com.example.demo.dto.StudentResponse;
import com.example.demo.exception.ConflictException;
import com.example.demo.service.ClassSectionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClassSectionController.class)
class ClassSectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClassSectionService classSectionService;

    @Test
    void createReturns201WithLocation() throws Exception {
        when(classSectionService.create(any()))
                .thenReturn(new ClassSectionResponse(1L, "Grade 6 - A", "2025-2026", 0));

        mockMvc.perform(post("/api/v1/class-sections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Grade 6 - A","academicYear":"2025-2026"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/class-sections/1"))
                .andExpect(jsonPath("$.name").value("Grade 6 - A"));
    }

    @Test
    void createReturns400WhenNameBlank() throws Exception {
        mockMvc.perform(post("/api/v1/class-sections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","academicYear":"2025-2026"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createReturns409OnDuplicate() throws Exception {
        when(classSectionService.create(any()))
                .thenThrow(new ConflictException("duplicate section"));

        mockMvc.perform(post("/api/v1/class-sections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Grade 6 - A","academicYear":"2025-2026"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deleteReturns409WhenInUse() throws Exception {
        doThrow(new ConflictException("in use")).when(classSectionService).delete(1L);

        mockMvc.perform(delete("/api/v1/class-sections/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/v1/class-sections/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void listStudentsReturnsStudents() throws Exception {
        when(classSectionService.listStudents(1L)).thenReturn(
                List.of(new StudentResponse(1L, "Ada", "Lovelace", "R-1", true, 1L, "Grade 6 - A")));

        mockMvc.perform(get("/api/v1/class-sections/1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].classSectionName").value("Grade 6 - A"));
    }

    @Test
    void assignStudentReturns204() throws Exception {
        mockMvc.perform(post("/api/v1/class-sections/1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentId":10}
                                """))
                .andExpect(status().isNoContent());

        verify(classSectionService).assignStudent(1L, 10L);
    }

    @Test
    void assignStudentReturns400WhenStudentIdMissing() throws Exception {
        mockMvc.perform(post("/api/v1/class-sections/1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
