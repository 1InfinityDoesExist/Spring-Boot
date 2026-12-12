package com.codivora.async.context;

import java.util.Map;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/context")
public class ContextController {

  private final ContextService service;

  public ContextController(ContextService service) {
    this.service = service;
  }

  @GetMapping("/mdc")
  public Map<String, Object> mdc() {
    MDC.put("traceId", "T-42");
    try {
      String withDecorator = service.withDecorator().join();
      String withoutDecorator = service.withoutDecorator().join();
      return Map.of(
          "requestTraceId",
          "T-42",
          "withDecorator",
          withDecorator,
          "withoutDecorator",
          withoutDecorator,
          "verdict",
          "a TaskDecorator snapshots MDC at submit and restores it on the worker; the plain "
              + "pool loses it because a new thread is a new world");
    } finally {
      MDC.clear();
    }
  }
}
