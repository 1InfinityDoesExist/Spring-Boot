package com.codivora.lock.deadlock;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Service
public class DeadlockRunner {

  private final DeadlockService service;

  public DeadlockRunner(DeadlockService service) {
    this.service = service;
  }

  public DeadlockResult raceArgumentOrder() {
    service.reset();
    return race("argument order (tx-A: row 1 then 2 · tx-B: row 2 then 1)", false);
  }

  public DeadlockResult raceSortedOrder() {
    service.reset();
    return race("sorted order (both lock lowest id first)", true);
  }

  private DeadlockResult race(String orderingLabel, boolean sorted) {
    ExecutorService pool = Executors.newFixedThreadPool(2);
    Future<Boolean> a = pool.submit(() -> transfer(1L, 2L, sorted));
    Future<Boolean> b = pool.submit(() -> transfer(2L, 1L, sorted));
    int completed = 0;
    int victims = 0;
    for (Future<Boolean> future : List.of(a, b)) {
      try {
        future.get();
        completed++;
      } catch (ExecutionException e) {
        if (isDeadlock(e.getCause())) {
          victims++;
        } else {
          throw new IllegalStateException(e.getCause());
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
    pool.shutdown();
    boolean detected = victims > 0;
    return new DeadlockResult(
        orderingLabel,
        2,
        completed,
        victims,
        detected,
        detected
            ? "DEADLOCK: inconsistent lock order formed a cycle; the DB killed one victim"
            : "SAFE: consistent lock order made a cycle impossible; both transfers completed");
  }

  private boolean transfer(Long fromId, Long toId, boolean sorted) {
    if (sorted) {
      service.transferInSortedOrder(fromId, toId, 100);
    } else {
      service.transferInArgumentOrder(fromId, toId, 100);
    }
    return true;
  }

  private boolean isDeadlock(Throwable cause) {
    if (cause instanceof DataAccessException) {
      return true;
    }
    String message = cause == null ? "" : String.valueOf(cause.getMessage());
    return message.contains("Deadlock") || message.contains("40001");
  }
}
