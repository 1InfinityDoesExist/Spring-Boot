package com.codivora.layers.web;

import com.codivora.layers.dto.ErrorResponse;
import com.codivora.layers.service.InsufficientStockException;
import com.codivora.layers.service.OrderLimitExceededException;
import com.codivora.layers.service.OrderNotFoundException;
import java.time.Instant;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    List<String> details =
        ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + " " + error.getDefaultMessage())
            .toList();
    return build(HttpStatus.BAD_REQUEST, details);
  }

  @ExceptionHandler(OrderNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(OrderNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, List.of(ex.getMessage()));
  }

  @ExceptionHandler(OrderLimitExceededException.class)
  public ResponseEntity<ErrorResponse> handleLimit(OrderLimitExceededException ex) {
    return build(HttpStatus.UNPROCESSABLE_ENTITY, List.of(ex.getMessage()));
  }

  @ExceptionHandler(InsufficientStockException.class)
  public ResponseEntity<ErrorResponse> handleStock(InsufficientStockException ex) {
    return build(HttpStatus.CONFLICT, List.of(ex.getMessage()));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponse> handleIntegrity(DataIntegrityViolationException ex) {
    return build(HttpStatus.CONFLICT, List.of("Duplicate orderRef: the order already exists"));
  }

  private ResponseEntity<ErrorResponse> build(HttpStatus status, List<String> details) {
    ErrorResponse body =
        new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), details);
    return ResponseEntity.status(status).body(body);
  }
}
