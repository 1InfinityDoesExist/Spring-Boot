package com.codivora.intro.web;

import com.codivora.intro.model.dto.ErrorResponse;
import com.codivora.intro.service.PriceNotFoundException;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(PriceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(PriceNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, List.of(ex.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    List<String> details =
        ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + " " + error.getDefaultMessage())
            .toList();
    return build(HttpStatus.BAD_REQUEST, details);
  }

  private ResponseEntity<ErrorResponse> build(HttpStatus status, List<String> details) {
    ErrorResponse body =
        new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), details);
    return ResponseEntity.status(status).body(body);
  }
}
