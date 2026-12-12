package com.codivora.config.pricing;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PricingConfig {

  @Bean
  @ConditionalOnProperty(name = "features.new-pricing", havingValue = "true")
  public PricingEngine v2PricingEngine() {
    return new V2PricingEngine();
  }

  @Bean
  @ConditionalOnProperty(
      name = "features.new-pricing",
      havingValue = "false",
      matchIfMissing = true)
  public PricingEngine v1PricingEngine() {
    return new V1PricingEngine();
  }
}
