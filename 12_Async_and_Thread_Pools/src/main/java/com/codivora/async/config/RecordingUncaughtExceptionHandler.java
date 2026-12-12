package com.codivora.async.config;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.stereotype.Component;

@Component
public class RecordingUncaughtExceptionHandler implements AsyncUncaughtExceptionHandler {

  private final AtomicInteger lostCount = new AtomicInteger();
  private volatile String lastMethod = "none";
  private volatile String lastMessage = "none";

  @Override
  public void handleUncaughtException(Throwable ex, Method method, Object... params) {
    lostCount.incrementAndGet();
    lastMethod = method.getName();
    lastMessage = ex.getClass().getSimpleName() + ": " + ex.getMessage();
  }

  public int lostCount() {
    return lostCount.get();
  }

  public String lastMethod() {
    return lastMethod;
  }

  public String lastMessage() {
    return lastMessage;
  }
}
