package com.quickcart.catalog.common;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ApiResponse<Object>> responseStatus(ResponseStatusException ex) { return ResponseEntity.status(ex.getStatusCode()).body(ApiResponse.error(ex.getReason())); }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Object>> validation(MethodArgumentNotValidException ex) { return ResponseEntity.badRequest().body(ApiResponse.error("Invalid request payload")); }
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiResponse<Object>> badRequest(IllegalArgumentException ex) { return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage())); }
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Object>> general(Exception ex) {
    log.error("Unhandled catalog-service error", ex);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("Internal server error in catalog-service"));
  }
}
