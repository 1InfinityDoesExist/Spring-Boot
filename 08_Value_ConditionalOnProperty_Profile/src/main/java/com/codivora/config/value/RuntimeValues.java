package com.codivora.config.value;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RuntimeValues {
  private final String motd;
  private final int computedMaxRetries;

  public RuntimeValues(
      @Value("${app.motd:no motd set}") String motd,
      @Value("#{${pay.retry.attempts:3} * 2}") int computedMaxRetries) {
    this.motd = motd;
    this.computedMaxRetries = computedMaxRetries;
  }

  public String motd() {
    return motd;
  }

  public int computedMaxRetries() {
    return computedMaxRetries;
  }
}
