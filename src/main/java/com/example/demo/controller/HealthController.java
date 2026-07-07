package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

/**
 * Liveness endpoint used by the frontend to confirm backend connectivity.
 */
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    public record HealthStatus(String status, OffsetDateTime timestamp) {}

    @GetMapping
    public HealthStatus health() {
        return new HealthStatus("UP", OffsetDateTime.now());
    }
}