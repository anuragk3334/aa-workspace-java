package com.example.demo.dto;

import com.example.demo.entity.AttendanceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record AttendanceMarkRequest(
        @NotNull Long classSectionId,
        @NotNull LocalDate date,
        @NotEmpty @Valid List<Entry> entries
) {
    public record Entry(
            @NotNull Long studentId,
            @NotNull AttendanceStatus status
    ) {}
}
