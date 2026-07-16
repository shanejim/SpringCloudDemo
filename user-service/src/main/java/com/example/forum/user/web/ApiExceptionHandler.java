package com.example.forum.user.web;

import java.time.Instant;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler({IllegalArgumentException.class, BadCredentialsException.class})
  ResponseEntity<Problem> badRequest(RuntimeException e) {
    return ResponseEntity.badRequest().body(new Problem(Instant.now(), e.getMessage(), Map.of()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<Problem> invalid(MethodArgumentNotValidException e) {
    Map<String, String> fields = new LinkedHashMap<>();
    e.getBindingResult()
        .getFieldErrors()
        .forEach(x -> fields.putIfAbsent(x.getField(), x.getDefaultMessage()));
    return ResponseEntity.badRequest().body(new Problem(Instant.now(), "请求参数无效", fields));
  }

  record Problem(Instant timestamp, String message, Map<String, String> fields) {}
}
