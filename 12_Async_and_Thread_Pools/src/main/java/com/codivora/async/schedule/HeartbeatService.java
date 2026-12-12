package com.codivora.async.schedule;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class HeartbeatService {

  private final AtomicLong ticks = new AtomicLong();
  private volatile String lastThread = "not-yet-run";
  private volatile String lastAt = "not-yet-run";

  @Scheduled(fixedRate = 1000)
  public void heartbeat() {
    ticks.incrementAndGet();
    lastThread = Thread.currentThread().getName();
    lastAt = Instant.now().toString();
  }

  public long ticks() {
    return ticks.get();
  }

  public String lastThread() {
    return lastThread;
  }

  public String lastAt() {
    return lastAt;
  }
}
