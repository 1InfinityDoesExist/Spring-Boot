package com.codivora.status.exception;

public class InsufficientStockException extends RuntimeException {

  private final int requested;
  private final int available;

  public InsufficientStockException(String product, int requested, int available) {
    super("requested " + requested + " units of " + product + "; only " + available + " available");
    this.requested = requested;
    this.available = available;
  }

  public int getRequested() {
    return requested;
  }

  public int getAvailable() {
    return available;
  }
}
