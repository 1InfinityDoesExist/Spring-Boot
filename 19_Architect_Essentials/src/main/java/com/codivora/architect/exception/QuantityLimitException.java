package com.codivora.architect.exception;

public class QuantityLimitException extends RuntimeException {
  public QuantityLimitException(int requested, int limit) {
    super("quantity " + requested + " exceeds the configured limit of " + limit + " per order");
  }
}
