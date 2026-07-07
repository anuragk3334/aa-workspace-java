package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClassSectionRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 20) String academicYear
) {}
