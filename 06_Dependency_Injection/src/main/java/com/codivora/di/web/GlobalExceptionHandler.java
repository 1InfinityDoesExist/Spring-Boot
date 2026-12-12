package com.codivora.di.web;

import com.codivora.di.payment.UnknownPaymentMethodException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(UnknownPaymentMethodException.class)
  public ResponseEntity<ApiError> unknownMethod(UnknownPaymentMethodException e) {
    return ResponseEntity.badRequest()
        .body(new ApiError("UNKNOWN_METHOD", List.of(e.getMessage())));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> invalid(MethodArgumentNotValidException e) {
    List<String> details =
        e.getBindingResult().getFieldErrors().stream()
            .map(f -> f.getField() + " " + f.getDefaultMessage())
            .toList();
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(new ApiError("VALIDATION_FAILED", details));
  }

  public record ApiError(String code, List<String> details) {}
}
