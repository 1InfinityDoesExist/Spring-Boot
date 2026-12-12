package com.codivora.maven.service;

import com.codivora.maven.common.Catalog;
import com.codivora.maven.common.Sku;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PricingService {

  private final Catalog catalog = new Catalog();

  public int catalogSize() {
    return catalog.size();
  }

  public Sku firstSku() {
    return catalog.first();
  }

  public List<Sku> allSkus() {
    return List.copyOf(catalog.all());
  }

  public BigDecimal totalValue() {
    return catalog.all().stream().map(Sku::price).reduce(BigDecimal.ZERO, BigDecimal::add);
  }
}
