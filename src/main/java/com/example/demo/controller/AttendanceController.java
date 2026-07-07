package com.example.demo.controller;

import com.example.demo.dto.AttendanceMarkRequest;
import com.example.demo.dto.AttendanceRecordResponse;
import com.example.demo.dto.AttendanceSheetResponse;
import com.example.demo.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping
    public AttendanceSheetResponse sheet(
            @RequestParam Long classSectionId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return attendanceService.getSheet(classSectionId, date);
    }

    @PostMapping
    public ResponseEntity<List<AttendanceRecordResponse>> mark(
            @Valid @RequestBody AttendanceMarkRequest request) {
        var created = attendanceService.mark(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
