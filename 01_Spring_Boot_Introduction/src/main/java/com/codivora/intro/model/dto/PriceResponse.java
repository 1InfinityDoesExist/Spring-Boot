package com.codivora.intro.model.dto;

import com.codivora.intro.model.Currency;
import com.codivora.intro.model.Price;
import java.math.BigDecimal;

public record PriceResponse(String sku, BigDecimal amount, Currency currency) {

  public static PriceResponse from(Price price) {
    return new PriceResponse(price.sku(), price.amount(), price.currency());
  }
}
