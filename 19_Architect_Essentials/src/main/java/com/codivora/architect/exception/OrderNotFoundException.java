package com.codivora.architect.exception;

public class OrderNotFoundException extends RuntimeException {
  public OrderNotFoundException(long id) {
    super("order not found: " + id);
  }
}
