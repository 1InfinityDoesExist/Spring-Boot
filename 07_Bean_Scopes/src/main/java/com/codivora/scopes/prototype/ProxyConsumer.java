package com.codivora.scopes.prototype;

import org.springframework.stereotype.Service;

@Service
public class ProxyConsumer {
  private final ProxiedTaskContext proxiedTask;

  public ProxyConsumer(ProxiedTaskContext proxiedTask) {
    this.proxiedTask = proxiedTask;
  }

  public String currentId() {
    return proxiedTask.id();
  }

  public String proxyClass() {
    return proxiedTask.getClass().getName();
  }
}
