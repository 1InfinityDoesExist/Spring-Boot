package com.codivora.aop.aspect;

import com.codivora.aop.trace.AspectTrace;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(2)
public class TimingAspect {
  private final AspectTrace trace;

  public TimingAspect(AspectTrace trace) {
    this.trace = trace;
  }

  @Around("@annotation(com.codivora.aop.annotation.Timed)")
  public Object time(ProceedingJoinPoint pjp) throws Throwable {
    String signature = pjp.getSignature().toShortString();
    trace.record("@Timed ENTER " + signature);
    long startNanos = System.nanoTime();
    try {
      return pjp.proceed();
    } finally {
      long millis = (System.nanoTime() - startNanos) / 1_000_000;
      trace.record("@Timed EXIT " + signature + " took " + millis + "ms");
    }
  }
}
