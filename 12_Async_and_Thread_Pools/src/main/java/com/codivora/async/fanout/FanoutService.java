package com.codivora.async.fanout;

import java.util.concurrent.CompletableFuture;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class FanoutService {

  @Async("workPool")
  public CompletableFuture<String> fetch(String source, long millis) {
    sleep(millis);
    return CompletableFuture.completedFuture(
        source + " fetched on " + Thread.currentThread().getName());
  }

  private void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
