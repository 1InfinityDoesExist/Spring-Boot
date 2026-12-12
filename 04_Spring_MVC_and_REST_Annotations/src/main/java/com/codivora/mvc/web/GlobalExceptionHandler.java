package com.codivora.mvc.web;

import com.codivora.mvc.model.dto.ErrorResponse;
import com.codivora.mvc.service.ProductNotFoundException;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ProductNotFoundException.class)
  public ResponseEntity<ErrorResponse> notFound(ProductNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, "handling", List.of(ex.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex) {
    List<String> details =
        ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + " " + error.getDefaultMessage())
            .toList();
    return build(HttpStatus.BAD_REQUEST, "binding: validation (@Valid)", details);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> unreadable(HttpMessageNotReadableException ex) {
    return build(HttpStatus.BAD_REQUEST, "binding: body parse", List.of("Malformed request body"));
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponse> typeMismatch(MethodArgumentTypeMismatchException ex) {
    return build(
        HttpStatus.BAD_REQUEST,
        "binding: path/param conversion",
        List.of(ex.getName() + " could not be converted"));
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<ErrorResponse> missingParam(MissingServletRequestParameterException ex) {
    return build(
        HttpStatus.BAD_REQUEST,
        "binding: missing query param",
        List.of("Missing parameter " + ex.getParameterName()));
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ErrorResponse> methodNotAllowed(HttpRequestMethodNotSupportedException ex) {
    return build(
        HttpStatus.METHOD_NOT_ALLOWED, "mapping: verb", List.of("Method " + ex.getMethod()));
  }

  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  public ResponseEntity<ErrorResponse> unsupportedMedia(HttpMediaTypeNotSupportedException ex) {
    return build(
        HttpStatus.UNSUPPORTED_MEDIA_TYPE,
        "binding: Content-Type (consumes)",
        List.of("Unsupported Content-Type " + ex.getContentType()));
  }

  @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
  public ResponseEntity<ErrorResponse> notAcceptable(HttpMediaTypeNotAcceptableException ex) {
    return build(
        HttpStatus.NOT_ACCEPTABLE,
        "conversion: Accept (produces)",
        List.of("No representation for the requested Accept type"));
  }

  private ResponseEntity<ErrorResponse> build(
      HttpStatus status, String stage, List<String> details) {
    ErrorResponse body =
        new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), stage, details);
    return ResponseEntity.status(status).body(body);
  }
}
