package com.codivora.errors.exception;

import org.springframework.http.HttpStatus;

public class DuplicateOrderException extends ApiException {

  public DuplicateOrderException(String idempotencyKey) {
    super(
        HttpStatus.CONFLICT,
        "duplicate-order",
        "Duplicate order",
        "an order with idempotency key '" + idempotencyKey + "' already exists");
  }
}
