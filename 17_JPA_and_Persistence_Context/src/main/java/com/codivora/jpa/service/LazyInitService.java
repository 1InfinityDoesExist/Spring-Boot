package com.codivora.jpa.service;

import com.codivora.jpa.domain.CustomerOrder;
import com.codivora.jpa.dto.OrderView;
import com.codivora.jpa.repository.CustomerOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LazyInitService {

  private final CustomerOrderRepository orders;

  public LazyInitService(CustomerOrderRepository orders) {
    this.orders = orders;
  }

  @Transactional(readOnly = true)
  public CustomerOrder loadDetached(long id) {
    return orders.findById(id).orElseThrow();
  }

  @Transactional(readOnly = true)
  public OrderView loadAsView(long id) {
    CustomerOrder order = orders.findById(id).orElseThrow();
    return OrderView.from(order);
  }
}
