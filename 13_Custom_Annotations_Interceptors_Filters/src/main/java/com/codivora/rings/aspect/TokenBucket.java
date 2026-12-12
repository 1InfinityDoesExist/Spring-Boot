package com.codivora.rings.aspect;

public class TokenBucket {

  private final int capacity;
  private final double refillPerNano;
  private double tokens;
  private long lastRefillNanos;

  public TokenBucket(int perMinute) {
    this.capacity = perMinute;
    this.tokens = perMinute;
    this.refillPerNano = perMinute / 60_000_000_000d;
    this.lastRefillNanos = System.nanoTime();
  }

  public synchronized boolean tryConsume() {
    long now = System.nanoTime();
    tokens = Math.min(capacity, tokens + (now - lastRefillNanos) * refillPerNano);
    lastRefillNanos = now;
    if (tokens >= 1d) {
      tokens -= 1d;
      return true;
    }
    return false;
  }
}
