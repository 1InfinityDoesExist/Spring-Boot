package com.codivora.errors.web;

import com.codivora.errors.exception.ApiException;
import com.codivora.errors.exception.InsufficientStockException;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class GlobalExceptionAdvice extends ResponseEntityExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionAdvice.class);

  @ExceptionHandler(InsufficientStockException.class)
  public ProblemDetail handleStock(InsufficientStockException ex) {
    ProblemDetail problem = problemFrom(ex);
    problem.setProperty("requested", ex.getRequested());
    problem.setProperty("available", ex.getAvailable());
    problem.setProperty("handledBy", "handleStock (most specific type wins)");
    return problem;
  }

  @ExceptionHandler(ApiException.class)
  public ProblemDetail handleApi(ApiException ex) {
    ProblemDetail problem = problemFrom(ex);
    problem.setProperty("handledBy", "handleApi (base type — closest ancestor)");
    return problem;
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST, "request parameters failed validation");
    problem.setType(URI.create("https://api.codivora.example/problems/validation"));
    problem.setTitle("Validation failed");
    List<Map<String, String>> errors =
        ex.getConstraintViolations().stream()
            .map(
                violation ->
                    Map.of(
                        "param", lastNode(violation.getPropertyPath().toString()),
                        "message", violation.getMessage()))
            .toList();
    problem.setProperty("errors", errors);
    problem.setProperty("handledBy", "handleConstraintViolation (param-validation twin)");
    return problem;
  }

  @ExceptionHandler(Exception.class)
  public ProblemDetail handleUnexpected(Exception ex) {
    String reference = UUID.randomUUID().toString().substring(0, 8);
    log.error("[ref={}] unhandled exception", reference, ex);
    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error. Reference: " + reference);
    problem.setType(URI.create("https://api.codivora.example/problems/internal"));
    problem.setTitle("Internal error");
    problem.setProperty("reference", reference);
    problem.setProperty(
        "handledBy", "handleUnexpected (catch-all — logs truth, returns reference)");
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
    problem.setTitle("Validation failed");
    List<Map<String, String>> errors =
        ex.getFieldErrors().stream()
            .map(
                field ->
                    Map.of(
                        "field", field.getField(),
                        "message", String.valueOf(field.getDefaultMessage()),
                        "rejected", String.valueOf(field.getRejectedValue())))
            .toList();
    problem.setProperty("errors", errors);
    problem.setProperty("handledBy", "handleMethodArgumentNotValid (body-validation)");
    return handleExceptionInternal(ex, problem, headers, status, request);
  }

  private ProblemDetail problemFrom(ApiException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
    problem.setType(URI.create("https://api.codivora.example/problems/" + ex.getTypeSlug()));
    problem.setTitle(ex.getTitle());
    return problem;
  }

  private String lastNode(String path) {
    int dot = path.lastIndexOf('.');
    return dot < 0 ? path : path.substring(dot + 1);
  }
}
