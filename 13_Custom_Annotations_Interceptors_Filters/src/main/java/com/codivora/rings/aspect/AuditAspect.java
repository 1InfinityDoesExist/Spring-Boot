package com.codivora.rings.aspect;

import com.codivora.rings.annotation.Audited;
import com.codivora.rings.trace.TraceRecorder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditAspect {

  private final TraceRecorder trace;

  public AuditAspect(TraceRecorder trace) {
    this.trace = trace;
  }

  @Around("@annotation(audited)")
  public Object audit(ProceedingJoinPoint joinPoint, Audited audited) throws Throwable {
    trace.record(
        "ASPECT @Audited before (bean-method ring): " + joinPoint.getSignature().toShortString());
    try {
      return joinPoint.proceed();
    } finally {
      trace.record("ASPECT @Audited after");
    }
  }
}
