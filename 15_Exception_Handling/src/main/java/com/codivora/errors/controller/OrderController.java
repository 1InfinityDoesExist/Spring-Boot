package com.codivora.errors.controller;

import com.codivora.errors.dto.CreateOrderRequest;
import com.codivora.errors.exception.DuplicateOrderException;
import com.codivora.errors.exception.InsufficientStockException;
import com.codivora.errors.exception.OrderNotFoundException;
import jakarta.validation.constraints.Min;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
@Validated
public class OrderController {

  @GetMapping("/{id}")
  public Map<String, Object> get(@PathVariable long id) {
    if (id != 1) {
      throw new OrderNotFoundException(id);
    }
    return Map.of("id", 1, "item", "keyboard", "status", "SHIPPED");
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Map<String, Object> create(
      @jakarta.validation.Valid @RequestBody CreateOrderRequest request) {
    if (request.quantity() > 5) {
      throw new InsufficientStockException(request.item(), request.quantity(), 5);
    }
    return Map.of("created", request.item(), "quantity", request.quantity());
  }

  @GetMapping("/search")
  public Map<String, Object> search(@RequestParam @Min(1) int limit) {
    return Map.of("limit", limit, "results", java.util.List.of());
  }

  @PostMapping("/duplicate")
  public Map<String, Object> duplicate(
      @RequestParam(defaultValue = "key-123") String idempotencyKey) {
    throw new DuplicateOrderException(idempotencyKey);
  }

  @GetMapping("/teapot")
  public Map<String, Object> teapot() {
    throw new ResponseStatusException(HttpStatus.I_AM_A_TEAPOT, "short and stout");
  }

  @GetMapping("/boom")
  public Map<String, Object> boom() {
    throw new IllegalStateException("internal failure: db-password=hunter2, host=10.0.0.5");
  }
}
