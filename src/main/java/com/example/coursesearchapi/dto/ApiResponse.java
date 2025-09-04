package com.example.coursesearchapi.dto;

import java.time.LocalDateTime;

/**
 * Generic API Response wrapper
 * Provides consistent response structure across all endpoints
 */
public class ApiResponse<T> {
    
    private boolean success;
    private T data;
    private String error;
    private String message;
    private LocalDateTime timestamp;

    // Default constructor
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    // Success response constructor
    public ApiResponse(T data) {
        this();
        this.success = true;
        this.data = data;
    }

    // Error response constructor
    public ApiResponse(String error, String message) {
        this();
        this.success = false;
        this.error = error;
        this.message = message;
    }

    // Static factory methods
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data);
    }

    public static <T> ApiResponse<T> error(String error, String message) {
        return new ApiResponse<>(error, message);
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}