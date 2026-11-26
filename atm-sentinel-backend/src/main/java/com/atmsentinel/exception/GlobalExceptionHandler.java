
package com.atmsentinel.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

 private static final Logger log =
         LoggerFactory.getLogger(GlobalExceptionHandler.class);

 // Business rule errors - HTTP 400
 @ExceptionHandler(BusinessException.class)
 public ResponseEntity<?> business(BusinessException e) {
  return ResponseEntity.badRequest()
          .body(Map.of("error", e.getMessage()));
 }

 // Invalid operation or unavailable ATM component - HTTP 400
 @ExceptionHandler(IllegalArgumentException.class)
 public ResponseEntity<?> illegalArgument(IllegalArgumentException e) {
  return ResponseEntity.badRequest()
          .body(Map.of("error", e.getMessage()));
 }

 // Resource not found - HTTP 404
 @ExceptionHandler(ResourceNotFoundException.class)
 public ResponseEntity<?> missing(ResourceNotFoundException e) {
  return ResponseEntity.status(404)
          .body(Map.of("error", e.getMessage()));
 }

 // Validation errors - HTTP 400
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<?> validation(MethodArgumentNotValidException e) {
  return ResponseEntity.badRequest()
          .body(Map.of("error", "Validation failed"));
 }

 // Database errors - HTTP 409
 @ExceptionHandler(DataAccessException.class)
 public ResponseEntity<?> data(DataAccessException e) {
  log.error("ATM SENTINEL DATABASE ERROR:", e);

  return ResponseEntity.status(409)
          .body(Map.of(
                  "error",
                  "Database operation failed; verify schema and constraints"
          ));
 }

 // Invalid or missing JSON request body - HTTP 400
 @ExceptionHandler(HttpMessageNotReadableException.class)
 public ResponseEntity<Map<String, String>> badRequest(
         HttpMessageNotReadableException e) {

  return ResponseEntity.badRequest()
          .body(Map.of(
                  "error",
                  "Request body is missing or invalid JSON"
          ));
 }

 // Unexpected errors - HTTP 500
 @ExceptionHandler(Exception.class)
 public ResponseEntity<?> other(Exception e) {
  log.error("ATM SENTINEL API ERROR:", e);

  return ResponseEntity.status(500)
          .body(Map.of("error", "Internal server error"));
 }
}
