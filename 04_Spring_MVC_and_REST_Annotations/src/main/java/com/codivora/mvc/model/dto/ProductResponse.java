package com.codivora.mvc.model.dto;

import com.codivora.mvc.model.Category;
import com.codivora.mvc.model.Product;
import java.math.BigDecimal;

public record ProductResponse(
    long id, String sku, String name, BigDecimal price, Category category) {

  public static ProductResponse from(Product product) {
    return new ProductResponse(
        product.id(), product.sku(), product.name(), product.price(), product.category());
  }
}
