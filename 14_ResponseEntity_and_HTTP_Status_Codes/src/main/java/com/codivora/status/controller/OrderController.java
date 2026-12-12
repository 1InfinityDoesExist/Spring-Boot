package com.codivora.status.controller;

import com.codivora.status.dto.CreateOrderRequest;
import com.codivora.status.dto.OrderView;
import com.codivora.status.dto.ReplaceOrderRequest;
import com.codivora.status.model.Order;
import com.codivora.status.service.OrderService;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private final OrderService service;

  public OrderController(OrderService service) {
    this.service = service;
  }

  @GetMapping
  public ResponseEntity<List<OrderView>> list() {
    return ResponseEntity.ok(service.findAll().stream().map(OrderView::of).toList());
  }

  @GetMapping("/{id}")
  public ResponseEntity<OrderView> get(@PathVariable long id, WebRequest webRequest) {
    return service
        .find(id)
        .map(
            order -> {
              String etag = "\"" + order.getVersion() + "\"";
              if (webRequest.checkNotModified(etag)) {
                return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(etag).<OrderView>build();
              }
              return ResponseEntity.ok()
                  .eTag(etag)
                  .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)))
                  .body(OrderView.of(order));
            })
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<OrderView> create(@Valid @RequestBody CreateOrderRequest request) {
    Order order = service.place(request);
    return ResponseEntity.created(URI.create("/api/orders/" + order.getId()))
        .body(OrderView.of(order));
  }

  @PutMapping("/{id}")
  public ResponseEntity<OrderView> replace(
      @PathVariable long id, @Valid @RequestBody ReplaceOrderRequest request) {
    OrderService.ReplaceResult result = service.replace(id, request);
    OrderView view = OrderView.of(result.order());
    if (result.created()) {
      return ResponseEntity.created(URI.create("/api/orders/" + id)).body(view);
    }
    return ResponseEntity.ok(view);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{id}/cancel")
  public ResponseEntity<OrderView> cancel(@PathVariable long id) {
    return ResponseEntity.ok(OrderView.of(service.cancel(id)));
  }

  @PostMapping("/quick")
  @ResponseStatus(HttpStatus.CREATED)
  public OrderView quickCreate(@Valid @RequestBody CreateOrderRequest request) {
    return OrderView.of(service.place(request));
  }

  @GetMapping("/{id}/strict")
  public OrderView strictGet(@PathVariable long id) {
    return service
        .find(id)
        .map(OrderView::of)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "order " + id + " not found"));
  }
}
