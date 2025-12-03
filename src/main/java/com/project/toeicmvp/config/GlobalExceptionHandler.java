package com.project.toeicmvp.config;

import com.project.toeicmvp.util.ApiResponse;
import com.project.toeicmvp.util.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<String>> handleValidationException(ValidationException ex, WebRequest request) {
        return new ResponseEntity<>(
            ApiResponse.error(ex.getMessage()),
            HttpStatus.BAD_REQUEST
        );
    }
    
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleNotFound(NoHandlerFoundException ex, WebRequest request) {
        // Only handle API 404 errors, NOT static resources
        String requestUri = ex.getRequestURL();
        if (requestUri != null && (requestUri.contains("/api") || requestUri.contains("/admin"))) {
            return new ResponseEntity<>(
                ApiResponse.error("API endpoint không tìm thấy"),
                HttpStatus.NOT_FOUND
            );
        }
        // For other 404s, let the default handler deal with it
        return new ResponseEntity<>(
            ApiResponse.error("Tài nguyên không tìm thấy"),
            HttpStatus.NOT_FOUND
        );
    }
    
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<String>> handleRuntimeException(RuntimeException ex, WebRequest request) {
        return new ResponseEntity<>(
            ApiResponse.error("Lỗi xảy ra: " + ex.getMessage()),
            HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleException(Exception ex, WebRequest request) {
        return new ResponseEntity<>(
            ApiResponse.error("Lỗi không xác định"),
            HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}




