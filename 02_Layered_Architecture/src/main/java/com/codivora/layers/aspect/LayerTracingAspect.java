package com.codivora.layers.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LayerTracingAspect {

  private static final Logger log = LoggerFactory.getLogger(LayerTracingAspect.class);

  @Around("execution(* com.codivora.layers.service.OrderService+.*(..))")
  public Object traceService(ProceedingJoinPoint joinPoint) throws Throwable {
    String method = joinPoint.getSignature().toShortString();
    long start = System.nanoTime();
    log.info("cross-cutting: entering service {}", method);
    try {
      return joinPoint.proceed();
    } finally {
      long micros = (System.nanoTime() - start) / 1000;
      log.info("cross-cutting: exiting service {} ({} us)", method, micros);
    }
  }
}
