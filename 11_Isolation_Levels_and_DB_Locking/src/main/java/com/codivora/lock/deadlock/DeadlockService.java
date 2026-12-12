package com.codivora.lock.deadlock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeadlockService {

  private static final long HOLD_MILLIS = 150;

  private final WalletRepository repository;

  public DeadlockService(WalletRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public void reset() {
    repository.deleteAll();
    repository.saveAndFlush(new Wallet(1L, 1000));
    repository.saveAndFlush(new Wallet(2L, 1000));
  }

  @Transactional
  public void transferInArgumentOrder(Long fromId, Long toId, int amount) {
    Wallet from = repository.lockById(fromId);
    hold();
    Wallet to = repository.lockById(toId);
    from.debit(amount);
    to.credit(amount);
    repository.saveAndFlush(from);
    repository.saveAndFlush(to);
  }

  @Transactional
  public void transferInSortedOrder(Long fromId, Long toId, int amount) {
    Long first = Math.min(fromId, toId);
    Long second = Math.max(fromId, toId);
    repository.lockById(first);
    hold();
    repository.lockById(second);
    Wallet from = repository.findById(fromId).orElseThrow();
    Wallet to = repository.findById(toId).orElseThrow();
    from.debit(amount);
    to.credit(amount);
    repository.saveAndFlush(from);
    repository.saveAndFlush(to);
  }

  private void hold() {
    try {
      Thread.sleep(HOLD_MILLIS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
