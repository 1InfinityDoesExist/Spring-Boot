package com.codivora.scopes.prototype;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class TaskContext {
  private static final AtomicInteger CREATED = new AtomicInteger();

  private final String id = UUID.randomUUID().toString().substring(0, 8);

  public TaskContext() {
    CREATED.incrementAndGet();
  }

  public String id() {
    return id;
  }

  public static int totalCreated() {
    return CREATED.get();
  }
}
