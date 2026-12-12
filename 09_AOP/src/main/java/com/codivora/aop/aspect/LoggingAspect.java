package com.codivora.aop.aspect;

import com.codivora.aop.trace.AspectTrace;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(3)
public class LoggingAspect {
  private final AspectTrace trace;

  public LoggingAspect(AspectTrace trace) {
    this.trace = trace;
  }

  @Pointcut("execution(* com.codivora.aop.service.*.*(..))")
  public void serviceMethods() {}

  @Before("serviceMethods()")
  public void before(JoinPoint joinPoint) {
    trace.record("@Before " + joinPoint.getSignature().toShortString());
  }

  @AfterReturning(pointcut = "serviceMethods()", returning = "result")
  public void afterReturning(JoinPoint joinPoint, Object result) {
    trace.record("@AfterReturning " + joinPoint.getSignature().toShortString() + " -> " + result);
  }

  @AfterThrowing(pointcut = "serviceMethods()", throwing = "error")
  public void afterThrowing(JoinPoint joinPoint, Throwable error) {
    trace.record(
        "@AfterThrowing "
            + joinPoint.getSignature().toShortString()
            + " !! "
            + error.getClass().getSimpleName());
  }
}
