package com.codivora.architect.dto;

import com.codivora.architect.domain.Product;
import java.math.BigDecimal;

public record ProductView(Long id, String name, BigDecimal price, int stock) {

  public static ProductView from(Product product) {
    return new ProductView(
        product.getId(), product.getName(), product.getPrice(), product.getStock());
  }
}
