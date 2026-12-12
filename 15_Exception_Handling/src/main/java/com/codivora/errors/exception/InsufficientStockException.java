package com.codivora.errors.exception;

import org.springframework.http.HttpStatus;

public class InsufficientStockException extends ApiException {

  private final int requested;
  private final int available;

  public InsufficientStockException(String item, int requested, int available) {
    super(
        HttpStatus.UNPROCESSABLE_ENTITY,
        "insufficient-stock",
        "Insufficient stock",
        "requested " + requested + " of " + item + "; only " + available + " available");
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
