package com.codivora.beans.scope;

import org.springframework.stereotype.Component;

@Component
public class SingletonCounter {

  private final long instanceId = System.nanoTime();

  public long instanceId() {
    return instanceId;
  }
}
