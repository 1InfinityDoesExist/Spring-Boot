package com.codivora.di.scope;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class PricingWorker {
  private final PricingTask frozenTask;
  private final ObjectProvider<PricingTask> taskProvider;

  public PricingWorker(PricingTask frozenTask, ObjectProvider<PricingTask> taskProvider) {
    this.frozenTask = frozenTask;
    this.taskProvider = taskProvider;
  }

  public String frozenId() {
    return frozenTask.id();
  }

  public String freshId() {
    return taskProvider.getObject().id();
  }
}
