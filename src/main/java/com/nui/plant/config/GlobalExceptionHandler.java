package com.nui.plant.config;

import com.nui.plant.shared.DomainException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<?> domain(DomainException e) {
        return ResponseEntity.status(e.getStatus()).body(Map.of(
                "error", e.getCode(),
                "message", e.getMessage(),
                "timestamp", Instant.now().toString()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> generic(Exception e) {
        return ResponseEntity.status(500).body(Map.of(
                "error", "INTERNAL_ERROR",
                "message", e.getMessage() == null ? "unexpected" : e.getMessage(),
                "timestamp", Instant.now().toString()
        ));
    }
}
