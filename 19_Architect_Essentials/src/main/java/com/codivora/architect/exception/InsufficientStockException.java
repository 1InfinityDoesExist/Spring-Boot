package com.codivora.architect.exception;

public class InsufficientStockException extends RuntimeException {
  public InsufficientStockException(long productId, int requested, int available) {
    super(
        "insufficient stock for product "
            + productId
            + ": requested "
            + requested
            + ", available "
            + available);
  }
}
