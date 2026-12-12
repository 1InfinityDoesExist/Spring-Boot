package com.codivora.layers.dto;

import com.codivora.layers.domain.OrderEntity;
import java.math.BigDecimal;

public record OrderResponse(
    long id, String orderRef, long customerId, String item, int quantity, BigDecimal total) {

  public static OrderResponse from(OrderEntity entity) {
    return new OrderResponse(
        entity.getId(),
        entity.getOrderRef(),
        entity.getCustomerId(),
        entity.getItem(),
        entity.getQuantity(),
        entity.getTotal());
  }
}
