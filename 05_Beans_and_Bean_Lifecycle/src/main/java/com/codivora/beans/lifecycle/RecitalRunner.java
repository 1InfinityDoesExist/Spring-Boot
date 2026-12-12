package com.codivora.beans.lifecycle;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class RecitalRunner implements CommandLineRunner {

  @Override
  public void run(String... args) {
    LifecycleLog.reset();
    LifecycleLog.record("--- birth ---", "opening a child ApplicationContext");
    try (AnnotationConfigApplicationContext context =
        new AnnotationConfigApplicationContext(RecitalConfig.class)) {
      LifecycleLog.record("7 READY", "bean serves traffic; now closing the context");
      LifecycleLog.record("--- death ---", "closing the context (singletons only)");
    }
  }
}
