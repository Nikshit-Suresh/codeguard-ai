package com.example.aicodereview.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AiReviewException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(
            AiReviewException ex) {

        Map<String, String> errors = Map.of(
                "status","FAILED",
                "error","AI_REVIEW_FAILED",
                "message",ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(errors);
    }
}