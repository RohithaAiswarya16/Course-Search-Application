package com.example.coursesearchapi.controller;

import com.example.coursesearchapi.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Health Check Controller
 * Provides application health status endpoint
 */
@RestController
public class HealthController {

    /**
     * Health check endpoint
     * GET /health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("status", "UP");
        healthData.put("service", "Course Search API");
        healthData.put("version", "1.0.0");
        
        return ResponseEntity.ok(ApiResponse.success(healthData));
    }

    /**
     * Root endpoint with API documentation
     * GET /
     */
    @GetMapping("/")
    public ResponseEntity<ApiResponse<Map<String, Object>>> root() {
        Map<String, Object> apiInfo = new HashMap<>();
        apiInfo.put("message", "Course Search API");
        apiInfo.put("version", "1.0.0");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("search", "GET /api/search - Search courses with filters");
        endpoints.put("suggest", "GET /api/search/suggest - Get autocomplete suggestions");
        endpoints.put("filters", "GET /api/search/filters - Get available filter options");
        endpoints.put("course", "GET /api/search/{id} - Get course by ID");
        endpoints.put("health", "GET /health - Health check");
        
        apiInfo.put("endpoints", endpoints);
        
        return ResponseEntity.ok(ApiResponse.success(apiInfo));
    }
}