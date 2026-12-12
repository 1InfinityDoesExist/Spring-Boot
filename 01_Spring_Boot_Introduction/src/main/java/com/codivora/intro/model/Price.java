package com.codivora.intro.model;

import java.math.BigDecimal;

public record Price(String sku, BigDecimal amount, Currency currency) {

  public Price {
    if (sku == null || sku.isBlank()) {
      throw new IllegalArgumentException("sku must not be blank");
    }
    if (amount == null || amount.signum() <= 0) {
      throw new IllegalArgumentException("amount must be positive");
    }
    if (currency == null) {
      throw new IllegalArgumentException("currency must not be null");
    }
  }
}
