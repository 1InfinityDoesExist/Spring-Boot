package com.codivora.di.graph;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class BuildOrderLog {
  private final List<String> order = new CopyOnWriteArrayList<>();

  public void record(String bean) {
    order.add(bean);
  }

  public List<String> order() {
    return List.copyOf(order);
  }
}
