package com.codivora.jdbc.service;

import com.codivora.jdbc.domain.Order;
import com.codivora.jdbc.domain.OrderWithLines;
import com.codivora.jdbc.exception.OrderNotFoundException;
import com.codivora.jdbc.repository.OrderJdbcRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private final OrderJdbcRepository orders;

  public OrderService(OrderJdbcRepository orders) {
    this.orders = orders;
  }

  public List<Order> findAll() {
    return orders.findAll();
  }

  public Order findById(long id) {
    return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
  }

  public OrderWithLines findFull(long id) {
    return orders.findFullOrder(id).orElseThrow(() -> new OrderNotFoundException(id));
  }

  public int countByStatus(String status) {
    return orders.countByStatus(status);
  }

  public List<Order> search(String status, BigDecimal minTotal) {
    return orders.search(status, minTotal);
  }

  public long place(long customerId, BigDecimal total) {
    return orders.insert(customerId, "NEW", total);
  }

  public int advanceStatus(long id, String from, String to) {
    return orders.updateStatus(id, from, to);
  }

  @Transactional
  public void transferTotal(long fromId, long toId, BigDecimal amount, boolean fail) {
    orders.adjustTotal(fromId, amount.negate());
    if (fail) {
      throw new IllegalStateException(
          "simulated failure after first update — expect full rollback");
    }
    orders.adjustTotal(toId, amount);
  }

  public long bulkLoad(long customerId, int n, boolean batch) {
    orders.deleteBulk();
    return batch ? orders.insertBatch(customerId, n) : orders.insertLoop(customerId, n);
  }
}
