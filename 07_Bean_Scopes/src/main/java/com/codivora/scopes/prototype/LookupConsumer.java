package com.codivora.scopes.prototype;

import org.springframework.beans.factory.annotation.Lookup;
import org.springframework.stereotype.Service;

@Service
public abstract class LookupConsumer {

  public String currentId() {
    return createTask().id();
  }

  @Lookup
  protected abstract TaskContext createTask();
}
