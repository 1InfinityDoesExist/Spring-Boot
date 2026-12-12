package com.codivora.scopes.singleton;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class SingletonService {
  private final String instanceId = UUID.randomUUID().toString().substring(0, 8);
  private final AtomicLong threadSafeHits = new AtomicLong();

  public String instanceId() {
    return instanceId;
  }

  public long recordHit() {
    return threadSafeHits.incrementAndGet();
  }
}
