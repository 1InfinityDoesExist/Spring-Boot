package com.codivora.status.web;

import com.codivora.status.exception.InsufficientStockException;
import com.codivora.status.exception.OrderConflictException;
import com.codivora.status.exception.OrderNotFoundException;
import com.codivora.status.exception.ProductNotFoundException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionAdvice extends ResponseEntityExceptionHandler {

  @ExceptionHandler({OrderNotFoundException.class, ProductNotFoundException.class})
  public ProblemDetail handleNotFound(RuntimeException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    problem.setType(URI.create("https://api.codivora.example/problems/not-found"));
    problem.setTitle("Resource not found");
    return problem;
  }

  @ExceptionHandler(InsufficientStockException.class)
  public ProblemDetail handleUnprocessable(InsufficientStockException ex) {
    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    problem.setType(URI.create("https://api.codivora.example/problems/insufficient-stock"));
    problem.setTitle("Insufficient stock");
    problem.setProperty("requested", ex.getRequested());
    problem.setProperty("available", ex.getAvailable());
    return problem;
  }

  @ExceptionHandler(OrderConflictException.class)
  public ProblemDetail handleConflict(OrderConflictException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    problem.setType(URI.create("https://api.codivora.example/problems/state-conflict"));
    problem.setTitle("State conflict");
    return problem;
  }

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    ProblemDetail problem = ex.getBody();
    problem.setType(URI.create("https://api.codivora.example/problems/validation"));
    problem.setTitle("Malformed request");
    Map<String, String> errors =
        ex.getBindingResult().getFieldErrors().stream()
            .collect(
                Collectors.toMap(
                    FieldError::getField,
                    FieldError::getDefaultMessage,
                    (first, second) -> second,
                    HashMap::new));
    problem.setProperty("errors", errors);
    return handleExceptionInternal(ex, problem, headers, status, request);
  }
}
