package com.codivora.scopes.prototype;

import org.springframework.stereotype.Service;

@Service
public class FrozenConsumer {
  private final TaskContext frozenTask;

  public FrozenConsumer(TaskContext frozenTask) {
    this.frozenTask = frozenTask;
  }

  public String currentId() {
    return frozenTask.id();
  }
}
