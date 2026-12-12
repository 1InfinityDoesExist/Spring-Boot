package com.codivora.async.proxy;

import java.util.concurrent.CompletableFuture;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SelfInvocationService {

  @Async("workPool")
  public CompletableFuture<String> runAsync() {
    return CompletableFuture.completedFuture(Thread.currentThread().getName());
  }

  public String throughSelfInvocation() {
    return runAsync().join();
  }
}
