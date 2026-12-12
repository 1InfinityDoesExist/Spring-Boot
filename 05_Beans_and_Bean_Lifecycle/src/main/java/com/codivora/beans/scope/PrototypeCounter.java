package com.codivora.beans.scope;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrototypeCounter {

  private final long instanceId = System.nanoTime();

  public long instanceId() {
    return instanceId;
  }
}
