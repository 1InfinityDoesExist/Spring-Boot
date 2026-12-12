package com.codivora.jpa.dto;

import com.codivora.jpa.domain.CustomerOrder;
import java.math.BigDecimal;
import java.util.List;

public record OrderView(
    Long id, String customerName, String status, BigDecimal total, List<ItemView> items) {

  public static OrderView from(CustomerOrder order) {
    List<ItemView> lines =
        order.getItems().stream()
            .map(i -> new ItemView(i.getId(), i.getSku(), i.getQty(), i.getPrice()))
            .toList();
    return new OrderView(
        order.getId(),
        order.getCustomer().getName(),
        order.getStatus().name(),
        order.getTotal(),
        lines);
  }
}
