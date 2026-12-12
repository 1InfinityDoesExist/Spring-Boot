package com.codivora.aop.aspect;

import com.codivora.aop.trace.AspectTrace;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1)
public class SecurityAspect {
  private final AspectTrace trace;

  public SecurityAspect(AspectTrace trace) {
    this.trace = trace;
  }

  @Around("@annotation(com.codivora.aop.annotation.Secured)")
  public Object secure(ProceedingJoinPoint pjp) throws Throwable {
    String signature = pjp.getSignature().toShortString();
    trace.record("@Secured ENTER (order 1, outer ring) " + signature);
    try {
      return pjp.proceed();
    } finally {
      trace.record("@Secured EXIT " + signature);
    }
  }
}
