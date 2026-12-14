package com.codivora.lock.inventory;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@Service
public class ConcurrencyRunner {

  private static final int MAX_OPTIMISTIC_ATTEMPTS = 20;

  private final InventoryService inventory;
  private final Map<Strategy, Function<AtomicInteger, BuyOutcome>> attempts;

  public ConcurrencyRunner(InventoryService inventory) {
    this.inventory = inventory;
    this.attempts = new EnumMap<>(Strategy.class);
    attempts.put(Strategy.NAIVE, retries -> inventory.naiveBuy());
    attempts.put(Strategy.PESSIMISTIC, retries -> inventory.pessimisticBuy());
    attempts.put(Strategy.ATOMIC, retries -> inventory.atomicBuy());
    attempts.put(Strategy.OPTIMISTIC, this::optimisticWithRetry);
  }

  public RaceResult run(String strategyName, int buyers, int startStock) {
    Strategy strategy = Strategy.valueOf(strategyName.toUpperCase());
    inventory.reset(startStock);

    AtomicInteger sold = new AtomicInteger();
    AtomicInteger rejected = new AtomicInteger();
    AtomicInteger retries = new AtomicInteger();

    ExecutorService pool = Executors.newFixedThreadPool(Math.min(buyers, 64));
    CountDownLatch startGate = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(buyers);

    for (int i = 0; i < buyers; i++) {
      pool.submit(
          () -> {
            try {
              startGate.await();
              BuyOutcome outcome = attempt(strategy, retries);
              if (outcome.sold()) {
                sold.incrementAndGet();
              } else {
                rejected.incrementAndGet();
              }
            } catch (InterruptedException e) {
              Thread.currentThread().interrupt();
            } finally {
              done.countDown();
            }
          });
    }

    startGate.countDown();
    awaitQuietly(done);
    pool.shutdown();

    int finalStock = inventory.currentStock();
    boolean oversold = sold.get() > startStock || finalStock < 0;
    return new RaceResult(
        strategy.name(),
        buyers,
        startStock,
        sold.get(),
        rejected.get(),
        finalStock,
        retries.get(),
        oversold,
        oversold
            ? "BUG: sold more than existed — the lost update oversold the item"
            : "CORRECT: sold == units consumed, stock never went negative");
  }

  private BuyOutcome attempt(Strategy strategy, AtomicInteger retries) {
    return attempts.get(strategy).apply(retries);
  }

  private BuyOutcome optimisticWithRetry(AtomicInteger retries) {
    for (int attempt = 0; attempt < MAX_OPTIMISTIC_ATTEMPTS; attempt++) {
      try {
        return inventory.optimisticAttempt();
      } catch (ObjectOptimisticLockingFailureException | CannotAcquireLockException conflict) {
        retries.incrementAndGet();
      }
    }
    return BuyOutcome.rejected("gave up after " + MAX_OPTIMISTIC_ATTEMPTS + " optimistic retries");
  }

  private void awaitQuietly(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private enum Strategy {
    NAIVE,
    OPTIMISTIC,
    PESSIMISTIC,
    ATOMIC
  }
}
