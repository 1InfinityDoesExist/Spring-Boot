package com.codivora.lock.deadlock;

public record DeadlockResult(
    String lockOrdering,
    int transfers,
    int completed,
    int deadlockVictims,
    boolean deadlockDetected,
    String verdict) {}
