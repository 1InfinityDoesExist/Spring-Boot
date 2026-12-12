package com.codivora.rings.trace;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TraceRecorder {

  private final ThreadLocal<List<String>> current = new ThreadLocal<>();
  private volatile List<String> lastCompleted = List.of();

  public void start() {
    current.set(new ArrayList<>());
  }

  public void record(String event) {
    List<String> events = current.get();
    if (events != null) {
      events.add(event);
    }
  }

  public List<String> snapshot() {
    List<String> events = current.get();
    return events == null ? List.of() : List.copyOf(events);
  }

  public void complete() {
    List<String> events = current.get();
    if (events != null) {
      lastCompleted = List.copyOf(events);
    }
    current.remove();
  }

  public List<String> lastCompleted() {
    return lastCompleted;
  }
}
