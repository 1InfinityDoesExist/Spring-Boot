package com.codivora.status.service;

import com.codivora.status.dto.CreateOrderRequest;
import com.codivora.status.dto.ReplaceOrderRequest;
import com.codivora.status.exception.InsufficientStockException;
import com.codivora.status.exception.OrderConflictException;
import com.codivora.status.exception.OrderNotFoundException;
import com.codivora.status.exception.ProductNotFoundException;
import com.codivora.status.model.Order;
import com.codivora.status.model.OrderStatus;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongFunction;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

  private static final Map<OrderStatus, LongFunction<String>> CANCEL_CONFLICTS =
      cancelConflicts();

  private final Map<Long, Order> orders = new ConcurrentHashMap<>();
  private final Map<String, Integer> catalog =
      new ConcurrentHashMap<>(Map.of("keyboard", 10, "mouse", 0, "monitor", 3));
  private final AtomicLong sequence = new AtomicLong();

  public OrderService() {
    long id = sequence.incrementAndGet();
    orders.put(id, new Order(id, "seed-customer", "keyboard", 1, OrderStatus.SHIPPED));
  }

  public Order place(CreateOrderRequest request) {
    Integer available = catalog.get(request.product());
    if (available == null) {
      throw new ProductNotFoundException(request.product());
    }
    if (request.quantity() > available) {
      throw new InsufficientStockException(request.product(), request.quantity(), available);
    }
    catalog.put(request.product(), available - request.quantity());
    long id = sequence.incrementAndGet();
    Order order =
        new Order(id, request.customer(), request.product(), request.quantity(), OrderStatus.NEW);
    orders.put(id, order);
    return order;
  }

  public Optional<Order> find(long id) {
    return Optional.ofNullable(orders.get(id));
  }

  public Order getOrThrow(long id) {
    return find(id).orElseThrow(() -> new OrderNotFoundException(id));
  }

  public List<Order> findAll() {
    return List.copyOf(orders.values());
  }

  public ReplaceResult replace(long id, ReplaceOrderRequest request) {
    Order existing = orders.get(id);
    if (existing == null) {
      Order created =
          new Order(
              id, request.customer(), request.product(), request.quantity(), request.status());
      orders.put(id, created);
      sequence.updateAndGet(current -> Math.max(current, id));
      return new ReplaceResult(created, true);
    }
    existing.replaceWith(
        request.customer(), request.product(), request.quantity(), request.status());
    return new ReplaceResult(existing, false);
  }

  public void delete(long id) {
    orders.remove(id);
  }

  public Order cancel(long id) {
    Order order = getOrThrow(id);
    LongFunction<String> conflict = CANCEL_CONFLICTS.get(order.getStatus());
    if (conflict != null) {
      throw new OrderConflictException(conflict.apply(id));
    }
    order.cancel();
    return order;
  }

  private static Map<OrderStatus, LongFunction<String>> cancelConflicts() {
    Map<OrderStatus, LongFunction<String>> conflicts = new EnumMap<>(OrderStatus.class);
    conflicts.put(
        OrderStatus.SHIPPED, id -> "order " + id + " already shipped and cannot be cancelled");
    conflicts.put(OrderStatus.CANCELLED, id -> "order " + id + " is already cancelled");
    return conflicts;
  }

  public record ReplaceResult(Order order, boolean created) {}
}
