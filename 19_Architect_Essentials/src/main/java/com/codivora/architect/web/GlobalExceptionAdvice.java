package com.codivora.architect.web;

import com.codivora.architect.config.CorrelationIdFilter;
import com.codivora.architect.exception.InsufficientStockException;
import com.codivora.architect.exception.OrderNotFoundException;
import com.codivora.architect.exception.ProductNotFoundException;
import com.codivora.architect.exception.QuantityLimitException;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionAdvice {

  @ExceptionHandler({ProductNotFoundException.class, OrderNotFoundException.class})
  public ProblemDetail notFound(RuntimeException e) {
    return problem(HttpStatus.NOT_FOUND, e.getMessage());
  }

  @ExceptionHandler(InsufficientStockException.class)
  public ProblemDetail conflict(InsufficientStockException e) {
    return problem(HttpStatus.CONFLICT, e.getMessage());
  }

  @ExceptionHandler(QuantityLimitException.class)
  public ProblemDetail unprocessable(QuantityLimitException e) {
    return problem(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail invalid(MethodArgumentNotValidException e) {
    String detail =
        e.getBindingResult().getFieldErrors().stream()
            .map(fe -> fe.getField() + " " + fe.getDefaultMessage())
            .findFirst()
            .orElse("validation failed");
    return problem(HttpStatus.BAD_REQUEST, detail);
  }

  @ExceptionHandler(IllegalStateException.class)
  public ProblemDetail illegalState(IllegalStateException e) {
    return problem(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
  }

  private ProblemDetail problem(HttpStatus status, String detail) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setTitle(status.getReasonPhrase());
    problem.setProperty("correlationId", MDC.get(CorrelationIdFilter.MDC_KEY));
    return problem;
  }
}
