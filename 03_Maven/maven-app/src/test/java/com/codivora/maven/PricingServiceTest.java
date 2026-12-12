package com.codivora.maven;

import static org.assertj.core.api.Assertions.assertThat;

import com.codivora.maven.service.PricingService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PricingServiceTest {

  private final PricingService pricingService = new PricingService();

  @Test
  void catalogFromCommonModuleIsWired() {
    assertThat(pricingService.catalogSize()).isEqualTo(3);
    assertThat(pricingService.firstSku().id()).isEqualTo("SKU-1");
  }

  @Test
  void totalValueSumsGuavaBackedCatalog() {
    assertThat(pricingService.totalValue()).isEqualByComparingTo(new BigDecimal("5.90"));
  }
}
