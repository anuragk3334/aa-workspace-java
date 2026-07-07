package com.example.demo.dto;

public record StudentResponse(
        Long id,
        String firstName,
        String lastName,
        String rollNumber,
        boolean active,
        Long classSectionId,
        String classSectionName
) {}
