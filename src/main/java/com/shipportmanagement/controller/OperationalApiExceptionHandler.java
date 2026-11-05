package com.shipportmanagement.controller;

import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.exception.AllocationConflictException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class OperationalApiExceptionHandler {
    @ExceptionHandler(AllocationConflictException.class)
    public ResponseEntity<Map<String, Object>> handleAllocationConflict(AllocationConflictException exception) {
        return ResponseEntity.status(exception.getStatus()).body(Map.of(
                "message", exception.getMessage(),
                "conflicts", exception.getConflicts()));
    }

    @ExceptionHandler(OperationalApiException.class)
    public ResponseEntity<Map<String, String>> handleOperationalError(OperationalApiException exception) {
        return ResponseEntity.status(exception.getStatus()).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest().body(Map.of("message", "The request body is missing or contains invalid JSON."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataConflict(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "The operation conflicts with existing records."));
    }
}
