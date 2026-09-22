package com.example.datn_su26.controller;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice(assignableTypes = ShippingApiController.class)
public class ShippingApiExceptionHandler {
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    ResponseEntity<Map<String, String>> business(RuntimeException exception) { return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", exception.getMessage())); }
}
