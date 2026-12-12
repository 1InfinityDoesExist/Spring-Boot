package com.codivora.errors.exception;

import org.springframework.http.HttpStatus;

public class OrderNotFoundException extends ApiException {

  public OrderNotFoundException(long id) {
    super(HttpStatus.NOT_FOUND, "order-not-found", "Order not found", "order " + id + " not found");
  }
}
