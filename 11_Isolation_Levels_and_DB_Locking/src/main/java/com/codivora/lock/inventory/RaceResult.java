package com.codivora.lock.inventory;

public record RaceResult(
    String strategy,
    int buyers,
    int startStock,
    int soldCount,
    int rejectedCount,
    int finalStock,
    int retries,
    boolean oversold,
    String verdict) {}
