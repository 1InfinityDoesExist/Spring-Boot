package com.codivora.lock.anomaly;

public record AnomalyResult(
    String phenomenon,
    String isolationLevel,
    String firstRead,
    String secondRead,
    boolean anomalyObserved,
    String verdict) {}
