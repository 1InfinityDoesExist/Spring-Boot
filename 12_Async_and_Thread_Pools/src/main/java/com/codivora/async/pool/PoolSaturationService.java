package com.codivora.async.pool;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

@Service
public class PoolSaturationService {

  private static final long TASK_MILLIS = 200;

  private final ThreadPoolTaskExecutor abortPool;
  private final ThreadPoolTaskExecutor callerRunsPool;

  public PoolSaturationService(
      @Qualifier("abortPool") ThreadPoolTaskExecutor abortPool,
      @Qualifier("callerRunsPool") ThreadPoolTaskExecutor callerRunsPool) {
    this.abortPool = abortPool;
    this.callerRunsPool = callerRunsPool;
  }

  public SaturationResult saturate(String poolName, int tasks) {
    ThreadPoolTaskExecutor pool = "abort".equalsIgnoreCase(poolName) ? abortPool : callerRunsPool;
    String policy = "abort".equalsIgnoreCase(poolName) ? "AbortPolicy" : "CallerRunsPolicy";
    String callerThread = Thread.currentThread().getName();

    Set<String> threads = ConcurrentHashMap.newKeySet();
    AtomicInteger onPool = new AtomicInteger();
    AtomicInteger onCaller = new AtomicInteger();
    AtomicInteger rejected = new AtomicInteger();
    CountDownLatch done = new CountDownLatch(tasks);

    for (int i = 0; i < tasks; i++) {
      Runnable task =
          () -> {
            String thread = Thread.currentThread().getName();
            threads.add(thread);
            if (thread.equals(callerThread)) {
              onCaller.incrementAndGet();
            } else {
              onPool.incrementAndGet();
            }
            sleep();
            done.countDown();
          };
      try {
        pool.execute(task);
      } catch (TaskRejectedException e) {
        rejected.incrementAndGet();
        done.countDown();
      }
    }

    awaitQuietly(done);
    return new SaturationResult(
        poolName,
        policy,
        tasks,
        onPool.get(),
        onCaller.get(),
        rejected.get(),
        List.copyOf(threads),
        verdict(policy, onCaller.get(), rejected.get()));
  }

  private String verdict(String policy, int onCaller, int rejected) {
    if ("AbortPolicy".equals(policy)) {
      return "core+queue filled, then extras REJECTED ("
          + rejected
          + ") — RejectedExecutionException becomes visible failure";
    }
    return "core+queue filled, then "
        + onCaller
        + " tasks ran on the CALLER thread — backpressure slows the caller down";
  }

  private void sleep() {
    try {
      Thread.sleep(TASK_MILLIS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private void awaitQuietly(CountDownLatch latch) {
    try {
      latch.await(30, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
