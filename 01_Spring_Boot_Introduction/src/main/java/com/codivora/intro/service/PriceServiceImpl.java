package com.codivora.intro.service;

import com.codivora.intro.model.Currency;
import com.codivora.intro.model.Price;
import com.codivora.intro.model.dto.PriceRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class PriceServiceImpl implements PriceService {

  private final Map<String, Price> catalogue = new ConcurrentHashMap<>();

  public PriceServiceImpl() {
    seed(new Price("SKU-COFFEE", new BigDecimal("4.50"), Currency.USD));
    seed(new Price("SKU-KEYBOARD", new BigDecimal("79.00"), Currency.EUR));
    seed(new Price("SKU-DESK", new BigDecimal("12999.00"), Currency.INR));
  }

  private void seed(Price price) {
    catalogue.put(price.sku(), price);
  }

  @Override
  public Price quote(String sku) {
    Price price = catalogue.get(sku);
    if (price == null) {
      throw new PriceNotFoundException(sku);
    }
    return price;
  }

  @Override
  public Price create(PriceRequest request) {
    Price price = new Price(request.sku(), request.amount(), request.currency());
    catalogue.put(price.sku(), price);
    return price;
  }

  @Override
  public List<Price> findAll() {
    return List.copyOf(catalogue.values());
  }
}
