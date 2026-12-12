package com.codivora.aop.service;

import com.codivora.aop.annotation.Retryable;
import com.codivora.aop.annotation.Secured;
import com.codivora.aop.annotation.Timed;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class AccountService {
  private final ObjectProvider<AccountService> self;
  private final AtomicInteger flakyCalls = new AtomicInteger();

  public AccountService(ObjectProvider<AccountService> self) {
    this.self = self;
  }

  @Timed
  public String transfer(long amount) {
    sleepQuietly(40);
    return "transferred " + amount;
  }

  public String selfInvokeTransfer(long amount) {
    return this.transfer(amount);
  }

  public String selfInvokeViaProxy(long amount) {
    return self.getObject().transfer(amount);
  }

  @Timed
  public final String finalTransfer(long amount) {
    return "final transfer " + amount;
  }

  @Retryable(maxAttempts = 3)
  public String flakyCharge() {
    int attempt = flakyCalls.incrementAndGet();
    if (attempt < 3) {
      throw new IllegalStateException("transient failure on attempt " + attempt);
    }
    return "charge succeeded on attempt " + attempt;
  }

  public void resetFlaky() {
    flakyCalls.set(0);
  }

  @Secured
  @Timed
  public String adminAction() {
    return "admin action done";
  }

  public String risky() {
    throw new IllegalStateException("kaboom");
  }

  private void sleepQuietly(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
