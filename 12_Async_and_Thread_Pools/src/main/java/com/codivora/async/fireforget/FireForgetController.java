package com.codivora.async.fireforget;

import com.codivora.async.config.RecordingUncaughtExceptionHandler;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fire-forget")
public class FireForgetController {

  private final NotificationService service;
  private final RecordingUncaughtExceptionHandler handler;

  public FireForgetController(
      NotificationService service, RecordingUncaughtExceptionHandler handler) {
    this.service = service;
    this.handler = handler;
  }

  @PostMapping("/void")
  public Map<String, Object> voidExceptionVanishes(
      @RequestParam(defaultValue = "true") boolean fail) {
    service.fireAndForget(fail);
    settle();
    return Map.of(
        "returnType", "void",
        "lostExceptionCount", handler.lostCount(),
        "lastLostMethod", handler.lastMethod(),
        "lastLostMessage", handler.lastMessage(),
        "verdict",
            "a void @Async exception has no caller; it lands in AsyncUncaughtExceptionHandler");
  }

  @PostMapping("/future")
  public Map<String, Object> futureCarriesException(
      @RequestParam(defaultValue = "true") boolean fail) {
    String outcome =
        service
            .withFuture(fail)
            .handle((value, error) -> error == null ? value : "recovered: " + error.getMessage())
            .join();
    return Map.of(
        "returnType", "CompletableFuture",
        "outcome", outcome,
        "verdict", "the future completes exceptionally; handle()/exceptionally() can recover it");
  }

  private void settle() {
    try {
      Thread.sleep(300);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
