package com.codivora.scopes.custom;

import java.util.UUID;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("thread")
public class ThreadBoundContext {
  private final String id = UUID.randomUUID().toString().substring(0, 8);

  public String id() {
    return id;
  }
}
