package com.codivora.architect.dto;

import com.codivora.architect.domain.CustomerOrder;
import java.math.BigDecimal;

public record OrderView(Long id, Long productId, int quantity, BigDecimal total, String status) {

  public static OrderView from(CustomerOrder order) {
    return new OrderView(
        order.getId(),
        order.getProductId(),
        order.getQuantity(),
        order.getTotal(),
        order.getStatus().name());
  }
}
