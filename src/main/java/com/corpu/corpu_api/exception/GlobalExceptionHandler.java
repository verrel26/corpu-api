package com.corpu.corpu_api.exception;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(MethodArgumentNotValidException.class)
        @ResponseStatus(HttpStatus.BAD_REQUEST)

        public Map<String, Object> handleValidation(MethodArgumentNotValidException ex) {

                List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                                .map(error -> Map
                                                .of("field", error.getField(),
                                                                "message", error.getDefaultMessage()))
                                .toList();

                return Map.of(
                                "status", "error",
                                "message", "Validasi Gagal!",
                                "errors", errors);
        }

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<Map<String, Object>> handleStatus(ResponseStatusException ex) {

                String message = (ex.getReason() != null) ? ex.getReason() : "Terjadi kesalahan";

                return ResponseEntity.status(ex.getStatusCode())
                                .body(Map.of(
                                                "status", "error",
                                                "message", message));
        }
}
