package com.codivora.di.scope;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PricingTask {
  private static final AtomicInteger CREATED = new AtomicInteger();

  private final String id = UUID.randomUUID().toString().substring(0, 8);
  private final int sequence = CREATED.incrementAndGet();

  public String id() {
    return id;
  }

  public int sequence() {
    return sequence;
  }

  public static int totalCreated() {
    return CREATED.get();
  }
}
