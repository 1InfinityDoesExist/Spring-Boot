package com.codivora.scopes.prototype;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;

@Component
@Scope(value = "prototype", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class ProxiedTaskContext {
  private static final AtomicInteger CREATED = new AtomicInteger();

  private final String id = UUID.randomUUID().toString().substring(0, 8);

  public ProxiedTaskContext() {
    CREATED.incrementAndGet();
  }

  public String id() {
    return id;
  }

  public static int totalCreated() {
    return CREATED.get();
  }
}
