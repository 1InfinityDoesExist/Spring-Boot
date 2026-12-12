package com.codivora.architect.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "shop")
public class ShopProperties {

  @NotBlank private String currency;
  @NotBlank private String region;

  @Min(1)
  private int maxQuantityPerOrder;

  private boolean outboxRelayEnabled;

  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String currency) {
    this.currency = currency;
  }

  public String getRegion() {
    return region;
  }

  public void setRegion(String region) {
    this.region = region;
  }

  public int getMaxQuantityPerOrder() {
    return maxQuantityPerOrder;
  }

  public void setMaxQuantityPerOrder(int maxQuantityPerOrder) {
    this.maxQuantityPerOrder = maxQuantityPerOrder;
  }

  public boolean isOutboxRelayEnabled() {
    return outboxRelayEnabled;
  }

  public void setOutboxRelayEnabled(boolean outboxRelayEnabled) {
    this.outboxRelayEnabled = outboxRelayEnabled;
  }
}
