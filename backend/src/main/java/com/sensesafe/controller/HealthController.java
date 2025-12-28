package com.sensesafe.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

/**
 * Health check endpoint for monitoring service status
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @Autowired(required = false)
    private DataSource dataSource;

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "SenseSafe Backend");
        health.put("timestamp", System.currentTimeMillis());
        
        // Check database connection
        try {
            if (dataSource != null) {
                try (Connection conn = dataSource.getConnection()) {
                    health.put("database", "Connected");
                }
            } else {
                health.put("database", "Not configured");
            }
        } catch (Exception e) {
            health.put("database", "Error: " + e.getMessage());
        }
        
        return ResponseEntity.ok(health);
    }
}
