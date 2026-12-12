package com.codivora.scopes.request;

import org.springframework.stereotype.Service;

@Service
public class InboundService {
  private final CorrelationContext correlation;

  public InboundService(CorrelationContext correlation) {
    this.correlation = correlation;
  }

  public String seenCorrelationId() {
    return correlation.correlationId();
  }

  public String proxyClass() {
    return correlation.getClass().getName();
  }
}
