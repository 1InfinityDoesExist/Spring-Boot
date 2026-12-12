package com.codivora.async.context;

import java.util.concurrent.CompletableFuture;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ContextService {

  @Async("mdcPool")
  public CompletableFuture<String> withDecorator() {
    return CompletableFuture.completedFuture(seenTraceId());
  }

  @Async("plainPool")
  public CompletableFuture<String> withoutDecorator() {
    return CompletableFuture.completedFuture(seenTraceId());
  }

  private String seenTraceId() {
    String traceId = MDC.get("traceId");
    return (traceId == null ? "MISSING" : traceId) + " on " + Thread.currentThread().getName();
  }
}
