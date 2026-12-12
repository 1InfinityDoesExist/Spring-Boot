package com.codivora.layers.service;

public class OrderLimitExceededException extends RuntimeException {

  public OrderLimitExceededException() {
    super("Order total exceeds the allowed limit");
  }
}
