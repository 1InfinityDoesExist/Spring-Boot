package com.codivora.layers.web;

import com.codivora.layers.dto.CreateOrderRequest;
import com.codivora.layers.dto.OrderResponse;
import com.codivora.layers.service.OrderService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping
  public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
    OrderResponse response = orderService.place(request);
    return ResponseEntity.created(URI.create("/api/orders/" + response.id())).body(response);
  }

  @GetMapping("/{id}")
  public OrderResponse get(@PathVariable long id) {
    return orderService.get(id);
  }

  @GetMapping
  public List<OrderResponse> list(@RequestParam(required = false) Long customerId) {
    return customerId == null ? orderService.list() : orderService.byCustomer(customerId);
  }
}
