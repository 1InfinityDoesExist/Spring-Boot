package com.codivora.errors.controller;

import com.codivora.errors.exception.OrderNotFoundException;
import java.net.URI;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/special")
public class SpecialController {

  @GetMapping("/{id}")
  public Map<String, Object> get(@PathVariable long id) {
    throw new OrderNotFoundException(id);
  }

  @ExceptionHandler(OrderNotFoundException.class)
  public ProblemDetail localNotFound(OrderNotFoundException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    problem.setType(URI.create("https://api.codivora.example/problems/special-not-found"));
    problem.setTitle("Order not found (special)");
    problem.setProperty(
        "handledBy", "LOCAL @ExceptionHandler in SpecialController (local beats global)");
    return problem;
  }
}
