package com.codivora.architect.web;

import com.codivora.architect.dto.OrderView;
import com.codivora.architect.dto.PlaceOrderRequest;
import com.codivora.architect.service.OrderService;
import jakarta.validation.Valid;
import java.net.URI;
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

  private final OrderService orders;

  public OrderController(OrderService orders) {
    this.orders = orders;
  }

  @PostMapping
  public ResponseEntity<OrderView> place(
      @Valid @RequestBody PlaceOrderRequest request,
      @RequestParam(defaultValue = "false") boolean fail) {
    OrderView view = orders.place(request.productId(), request.quantity(), fail);
    return ResponseEntity.created(URI.create("/api/orders/" + view.id())).body(view);
  }

  @GetMapping("/{id}")
  public OrderView get(@PathVariable long id) {
    return orders.find(id);
  }
}
