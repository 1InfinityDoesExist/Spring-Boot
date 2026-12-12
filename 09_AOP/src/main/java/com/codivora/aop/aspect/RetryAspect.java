package com.codivora.aop.aspect;

import com.codivora.aop.annotation.Retryable;
import com.codivora.aop.trace.AspectTrace;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(0)
public class RetryAspect {
  private final AspectTrace trace;

  public RetryAspect(AspectTrace trace) {
    this.trace = trace;
  }

  @Around("@annotation(retryable)")
  public Object retry(ProceedingJoinPoint pjp, Retryable retryable) throws Throwable {
    int maxAttempts = retryable.maxAttempts();
    Throwable last = null;
    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        trace.record("@Retryable attempt " + attempt + "/" + maxAttempts);
        return pjp.proceed();
      } catch (Exception e) {
        last = e;
        trace.record("@Retryable attempt " + attempt + " failed: " + e.getMessage());
      }
    }
    throw last;
  }
}
