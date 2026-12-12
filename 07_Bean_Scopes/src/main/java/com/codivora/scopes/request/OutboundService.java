package com.codivora.scopes.request;

import org.springframework.stereotype.Service;

@Service
public class OutboundService {
  private final CorrelationContext correlation;

  public OutboundService(CorrelationContext correlation) {
    this.correlation = correlation;
  }

  public String seenCorrelationId() {
    return correlation.correlationId();
  }
}
