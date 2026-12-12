package com.codivora.maven.common;

import com.google.common.collect.ImmutableList;
import java.math.BigDecimal;

public class Catalog {

  private final ImmutableList<Sku> items =
      ImmutableList.of(
          new Sku("SKU-1", "Reactor Bolt", new BigDecimal("1.20")),
          new Sku("SKU-2", "Lifecycle Gear", new BigDecimal("3.75")),
          new Sku("SKU-3", "Transitive Spring", new BigDecimal("0.95")));

  public ImmutableList<Sku> all() {
    return items;
  }

  public int size() {
    return items.size();
  }

  public Sku first() {
    return items.get(0);
  }
}
