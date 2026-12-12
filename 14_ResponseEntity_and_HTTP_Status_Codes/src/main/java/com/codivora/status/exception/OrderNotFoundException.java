package com.codivora.status.exception;

public class OrderNotFoundException extends RuntimeException {

  public OrderNotFoundException(long id) {
    super("order " + id + " not found");
  }
}
