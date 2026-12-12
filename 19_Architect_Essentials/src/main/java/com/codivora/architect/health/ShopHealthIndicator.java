package com.codivora.architect.health;

import com.codivora.architect.config.ShopProperties;
import com.codivora.architect.repository.ProductRepository;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class ShopHealthIndicator implements HealthIndicator {

  private final ProductRepository products;
  private final ShopProperties config;

  public ShopHealthIndicator(ProductRepository products, ShopProperties config) {
    this.products = products;
    this.config = config;
  }

  @Override
  public Health health() {
    long catalogSize = products.count();
    if (catalogSize == 0) {
      return Health.down().withDetail("reason", "catalog empty").build();
    }
    return Health.up()
        .withDetail("region", config.getRegion())
        .withDetail("catalogSize", catalogSize)
        .withDetail("outboxRelay", config.isOutboxRelayEnabled() ? "enabled" : "disabled")
        .build();
  }
}
