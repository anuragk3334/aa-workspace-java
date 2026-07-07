package com.example.demo.dto;

import com.example.demo.entity.AttendanceStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * The marking sheet for one class section on one date: every student in the
 * section with their current status ({@code null} = not yet marked).
 */
public record AttendanceSheetResponse(
        Long classSectionId,
        LocalDate date,
        List<Row> rows
) {
    public record Row(
            Long studentId,
            String firstName,
            String lastName,
            String rollNumber,
            AttendanceStatus status
    ) {}
}
