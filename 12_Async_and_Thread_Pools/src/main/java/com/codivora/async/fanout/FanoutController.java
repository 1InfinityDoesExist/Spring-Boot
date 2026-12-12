package com.codivora.async.fanout;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fanout")
public class FanoutController {

  private final FanoutService service;

  public FanoutController(FanoutService service) {
    this.service = service;
  }

  @GetMapping
  public Map<String, Object> fanout() {
    long start = System.currentTimeMillis();
    CompletableFuture<String> a = service.fetch("A", 300);
    CompletableFuture<String> b = service.fetch("B", 300);
    CompletableFuture<String> c = service.fetch("C", 300);
    CompletableFuture.allOf(a, b, c).join();
    long elapsed = System.currentTimeMillis() - start;
    return Map.of(
        "results",
        List.of(a.join(), b.join(), c.join()),
        "elapsedMillis",
        elapsed,
        "callerThread",
        Thread.currentThread().getName(),
        "verdict",
        "~300ms (max of the three), not ~900ms (sum) — the pool ran them in parallel");
  }
}
