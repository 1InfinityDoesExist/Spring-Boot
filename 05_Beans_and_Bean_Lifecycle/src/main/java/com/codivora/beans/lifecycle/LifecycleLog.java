package com.codivora.beans.lifecycle;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LifecycleLog {

  private static final Logger log = LoggerFactory.getLogger("lifecycle");
  private static final List<String> events = new CopyOnWriteArrayList<>();
  private static final AtomicInteger step = new AtomicInteger();

  private LifecycleLog() {}

  public static void reset() {
    events.clear();
    step.set(0);
  }

  public static void record(String phase, String detail) {
    String entry = String.format("%02d. %-22s %s", step.incrementAndGet(), phase, detail);
    events.add(entry);
    log.info(entry);
  }

  public static List<String> events() {
    return List.copyOf(events);
  }
}
