package com.codivora.scopes.request;

import java.util.UUID;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

@Component
@Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class CorrelationContext {
  private final String correlationId = UUID.randomUUID().toString().substring(0, 8);

  public String correlationId() {
    return correlationId;
  }
}
