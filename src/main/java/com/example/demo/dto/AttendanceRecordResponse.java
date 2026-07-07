package com.example.demo.dto;

import com.example.demo.entity.AttendanceStatus;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record AttendanceRecordResponse(
        Long id,
        Long studentId,
        LocalDate date,
        AttendanceStatus status,
        OffsetDateTime markedAt
) {}
