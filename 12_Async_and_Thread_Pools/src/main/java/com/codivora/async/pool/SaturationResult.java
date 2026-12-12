package com.codivora.async.pool;

import java.util.List;

public record SaturationResult(
    String pool,
    String rejectionPolicy,
    int submitted,
    int ranOnPoolThreads,
    int ranOnCallerThread,
    int rejected,
    List<String> distinctThreads,
    String verdict) {}
