package com.codivora.scopes.prototype;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class ProviderConsumer {
  private final ObjectProvider<TaskContext> taskProvider;

  public ProviderConsumer(ObjectProvider<TaskContext> taskProvider) {
    this.taskProvider = taskProvider;
  }

  public String currentId() {
    return taskProvider.getObject().id();
  }
}
