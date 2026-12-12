package com.codivora.async.proxy;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/proxy")
public class SelfInvocationController {

  private final SelfInvocationService service;

  public SelfInvocationController(SelfInvocationService service) {
    this.service = service;
  }

  @GetMapping("/compare")
  public Map<String, Object> compare() {
    String requestThread = Thread.currentThread().getName();
    String externalCallThread = service.runAsync().join();
    String selfInvocationThread = service.throughSelfInvocation();
    boolean externalWasAsync = !externalCallThread.equals(requestThread);
    boolean selfInvocationWasAsync = !selfInvocationThread.equals(requestThread);
    return Map.of(
        "requestThread", requestThread,
        "externalCallThread", externalCallThread,
        "externalWasAsync", externalWasAsync,
        "selfInvocationThread", selfInvocationThread,
        "selfInvocationWasAsync", selfInvocationWasAsync,
        "verdict",
            "external call goes through the proxy (pool thread); self-invocation bypasses the "
                + "proxy and runs synchronously on the request thread");
  }
}
