package com.codivora.async.fireforget;

import java.util.concurrent.CompletableFuture;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

  @Async("workPool")
  public void fireAndForget(boolean fail) {
    if (fail) {
      throw new IllegalStateException("SMTP send failed on " + Thread.currentThread().getName());
    }
  }

  @Async("workPool")
  public CompletableFuture<String> withFuture(boolean fail) {
    if (fail) {
      return CompletableFuture.failedFuture(
          new IllegalStateException("SMTP send failed on " + Thread.currentThread().getName()));
    }
    return CompletableFuture.completedFuture("sent on " + Thread.currentThread().getName());
  }
}
