package com.codivora.aop.trace;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class AspectTrace {
  private final List<String> entries = new CopyOnWriteArrayList<>();

  public void clear() {
    entries.clear();
  }

  public void record(String entry) {
    entries.add(entry);
  }

  public List<String> snapshot() {
    return List.copyOf(entries);
  }
}
