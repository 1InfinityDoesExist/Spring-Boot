package com.codivora.rings.aspect;

import com.codivora.rings.annotation.RateLimited;
import com.codivora.rings.exception.TooManyRequestsException;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class RateLimitAspect {

  private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();

  @Around("@annotation(rateLimited)")
  public Object limit(ProceedingJoinPoint joinPoint, RateLimited rateLimited) throws Throwable {
    String key =
        joinPoint.getSignature().toShortString() + ":" + Arrays.toString(joinPoint.getArgs());
    TokenBucket bucket =
        buckets.computeIfAbsent(key, ignored -> new TokenBucket(rateLimited.perMinute()));
    if (!bucket.tryConsume()) {
      throw new TooManyRequestsException(
          "rate limit exceeded (" + rateLimited.perMinute() + "/min) for " + key);
    }
    return joinPoint.proceed();
  }
}
