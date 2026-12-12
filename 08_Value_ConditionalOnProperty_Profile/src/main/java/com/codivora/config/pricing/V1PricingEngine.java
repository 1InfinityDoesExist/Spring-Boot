package com.codivora.config.pricing;

public class V1PricingEngine implements PricingEngine {
  @Override
  public String version() {
    return "v1-legacy-pricing";
  }
}
