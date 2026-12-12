package com.codivora.jdbc.web;

import com.codivora.jdbc.domain.Order;
import com.codivora.jdbc.domain.OrderWithLines;
import com.codivora.jdbc.repository.OrderJdbcRepository;
import com.codivora.jdbc.repository.RawJdbcOrderRepository;
import com.codivora.jdbc.service.OrderService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private final OrderService orderService;
  private final OrderJdbcRepository orderRepository;
  private final RawJdbcOrderRepository rawRepository;

  public OrderController(
      OrderService orderService,
      OrderJdbcRepository orderRepository,
      RawJdbcOrderRepository rawRepository) {
    this.orderService = orderService;
    this.orderRepository = orderRepository;
    this.rawRepository = rawRepository;
  }

  @GetMapping
  public List<Order> list() {
    return orderService.findAll();
  }

  @GetMapping("/raw")
  public List<Order> rawByStatus(@RequestParam(defaultValue = "PAID") String status) {
    return rawRepository.findByStatus(status);
  }

  @GetMapping("/{id}")
  public Order byId(@PathVariable long id) {
    return orderService.findById(id);
  }

  @GetMapping("/{id}/full")
  public OrderWithLines fullById(@PathVariable long id) {
    return orderService.findFull(id);
  }

  @GetMapping("/count")
  public Map<String, Object> count(@RequestParam(defaultValue = "PAID") String status) {
    return Map.of("status", status, "count", orderService.countByStatus(status));
  }

  @GetMapping("/search")
  public List<Order> search(
      @RequestParam(defaultValue = "PAID") String status,
      @RequestParam(defaultValue = "0") BigDecimal minTotal) {
    return orderService.search(status, minTotal);
  }

  @GetMapping("/export")
  public Map<String, Object> export() {
    List<String> sink = new ArrayList<>();
    int rows = orderRepository.exportStatuses(sink);
    return Map.of("rowsWritten", rows, "sample", sink);
  }

  @PostMapping
  public ResponseEntity<Map<String, Object>> place(@Valid @RequestBody CreateOrderRequest request) {
    long id = orderService.place(request.customerId(), request.total());
    return ResponseEntity.created(URI.create("/api/orders/" + id))
        .body(Map.of("id", id, "note", "generated key returned via KeyHolder, one round trip"));
  }

  @PutMapping("/{id}/status")
  public Map<String, Object> advance(
      @PathVariable long id, @RequestParam String from, @RequestParam String to) {
    int updated = orderService.advanceStatus(id, from, to);
    return Map.of(
        "updated",
        updated,
        "note",
        updated == 0
            ? "row count 0 — someone changed status first or wrong id (lost-update guard)"
            : "you won the race, status advanced");
  }

  @PostMapping("/transfer")
  public Map<String, Object> transfer(
      @RequestParam long from,
      @RequestParam long to,
      @RequestParam BigDecimal amount,
      @RequestParam(defaultValue = "false") boolean fail) {
    orderService.transferTotal(from, to, amount, fail);
    return Map.of(
        "from", orderService.findById(from), "to", orderService.findById(to), "committed", true);
  }

  @PostMapping("/bulk")
  public Map<String, Object> bulk(
      @RequestParam(defaultValue = "5000") int n,
      @RequestParam(defaultValue = "true") boolean batch,
      @RequestParam(defaultValue = "1") long customerId) {
    long millis = orderService.bulkLoad(customerId, n, batch);
    return Map.of("mode", batch ? "batchUpdate" : "loop", "rows", n, "millis", millis);
  }
}
