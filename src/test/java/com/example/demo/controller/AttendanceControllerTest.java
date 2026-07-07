package com.example.demo.controller;

import com.example.demo.dto.AttendanceRecordResponse;
import com.example.demo.dto.AttendanceSheetResponse;
import com.example.demo.entity.AttendanceStatus;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.service.AttendanceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AttendanceController.class)
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AttendanceService attendanceService;

    private static final LocalDate TODAY = LocalDate.now();

    @Test
    void markReturns201() throws Exception {
        when(attendanceService.mark(any())).thenReturn(
                List.of(new AttendanceRecordResponse(1L, 10L, TODAY, AttendanceStatus.PRESENT, OffsetDateTime.now())));

        mockMvc.perform(post("/api/v1/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"classSectionId":1,"date":"%s","entries":[{"studentId":10,"status":"PRESENT"}]}
                                """.formatted(TODAY)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].status").value("PRESENT"));
    }

    @Test
    void markReturns400WhenEntriesEmpty() throws Exception {
        mockMvc.perform(post("/api/v1/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"classSectionId":1,"date":"%s","entries":[]}
                                """.formatted(TODAY)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void markReturns422WhenNotToday() throws Exception {
        when(attendanceService.mark(any()))
                .thenThrow(new BusinessRuleException("Attendance can only be marked for the current date"));

        mockMvc.perform(post("/api/v1/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"classSectionId":1,"date":"%s","entries":[{"studentId":10,"status":"PRESENT"}]}
                                """.formatted(TODAY.minusDays(1))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void getSheetReturnsRows() throws Exception {
        when(attendanceService.getSheet(eq(1L), any())).thenReturn(
                new AttendanceSheetResponse(1L, TODAY, List.of(
                        new AttendanceSheetResponse.Row(10L, "Ada", "Lovelace", "R-1", AttendanceStatus.PRESENT))));

        mockMvc.perform(get("/api/v1/attendance")
                        .param("classSectionId", "1")
                        .param("date", TODAY.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows[0].rollNumber").value("R-1"))
                .andExpect(jsonPath("$.rows[0].status").value("PRESENT"));
    }
}
